package com.itxinfei.finance.account.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itxinfei.finance.account.client.BankCardQueryClient;
import com.itxinfei.finance.account.client.ConsumerProfileClient;
import com.itxinfei.finance.account.client.DepositoryClient;
import com.itxinfei.finance.account.common.AccountErrorCode;
import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import com.itxinfei.finance.api.account.model.FundRecordDTO;
import com.itxinfei.finance.api.account.model.RechargeCmdDTO;
import com.itxinfei.finance.api.account.model.WithdrawCmdDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 充值/提现实现（FR-107/108）。
 *
 * <p>规则：本人已绑卡、金额合法、单笔限额；提现另需支付密码 + 短信双重验证、余额充足与单日累计限额。
 * 存管为模拟通道（验密明文），真实银行通道需改为跳转/签约模式。
 */
@Slf4j
@Service
public class FundServiceImpl implements FundService {

    /** 卡可用状态。 */
    private static final int CARD_STATUS_IN = 1;
    /** 用户正常状态。 */
    private static final int CONSUMER_STATUS_NORMAL = 1;

    @Value("${recharge.max-amount:50000}")
    private BigDecimal rechargeMaxAmount;
    @Value("${withdraw.max-amount-per-order:50000}")
    private BigDecimal withdrawMaxAmountPerOrder;
    @Value("${withdraw.max-amount-per-day:200000}")
    private BigDecimal withdrawMaxAmountPerDay;
    /** 提现手续费率（BR-W04 待定，默认 0）。 */
    @Value("${withdraw.fee-rate:0}")
    private BigDecimal withdrawFeeRate;

    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    @Autowired
    private WithdrawRecordMapper withdrawRecordMapper;
    @Autowired
    private PayPasswordService payPasswordService;
    @Autowired
    private ConsumerProfileClient consumerProfileClient;
    @Autowired
    private BankCardQueryClient bankCardQueryClient;
    @Autowired
    private DepositoryClient depositoryClient;
    @Autowired
    private AccountFlowService accountFlowService;
    @Autowired
    private SmsService smsService;

    @Override
    public FundRecordDTO recharge(String mobile, RechargeCmdDTO cmd) {
        Account account = currentAccount(mobile);
        ConsumerDTO profile = currentProfile(mobile);
        BankCardDTO card = matchCard(bankCardQueryClient.listByConsumerId(profile.getId()), cmd.getCardNumber());
        BigDecimal amount = requireValidAmount(cmd.getAmount());
        if (amount.compareTo(rechargeMaxAmount) > 0) {
            throw new BusinessException(AccountErrorCode.E_130704);
        }
        // 支付密码校验（失败按 FR-105 锁定计数）
        payPasswordService.verify(mobile, cmd.getPayPassword());

        String requestNo = newRequestNo();
        RechargeRecord record = new RechargeRecord()
                .setAccountId(account.getId())
                .setConsumerId(profile.getId())
                .setUserNo(profile.getUserNo())
                .setAmount(amount)
                .setCreateDate(LocalDateTime.now())
                .setRequestNo(requestNo)
                .setCallbackStatus(FundConstants.STATUS_PENDING);
        rechargeRecordMapper.insert(record);

        DepositoryClient.Result result = depositoryClient.recharge(profile.getUserNo(), amount,
                card.getBankCode(), card.getBankName(), card.getCardNumber(), card.getMobile(),
                cmd.getPayPassword(), requestNo);
        if (result.isSuccess()) {
            record.setCallbackStatus(FundConstants.STATUS_SUCCESS);
            rechargeRecordMapper.updateById(record);
            // 余额快照以存管末笔变动后余额为准（FR-106 AC2）；查询失败时允许为空，由对账补偿兜底
            DepositoryClient.Balance after = depositoryClient.queryBalance(profile.getUserNo());
            recordFlow(account.getId(), FundConstants.BIZ_TYPE_RECHARGE, amount,
                    FundConstants.DIRECTION_IN,
                    after == null ? null : after.getBalance(), requestNo);
        } else {
            record.setCallbackStatus(FundConstants.STATUS_FAIL);
            record.setRemark(result.getMessage());
            rechargeRecordMapper.updateById(record);
        }
        return toDTO(record);
    }

    @Override
    public FundRecordDTO withdraw(String mobile, WithdrawCmdDTO cmd) {
        Account account = currentAccount(mobile);
        ConsumerDTO profile = currentProfile(mobile);
        BankCardDTO card = matchCard(bankCardQueryClient.listByConsumerId(profile.getId()), cmd.getCardNumber());
        BigDecimal amount = requireValidAmount(cmd.getAmount());
        if (amount.compareTo(withdrawMaxAmountPerOrder) > 0) {
            throw new BusinessException(AccountErrorCode.E_130704);
        }
        // 双重验证：支付密码 + 短信验证码（BR-W03 建议口径，状态标注待定）
        payPasswordService.verify(mobile, cmd.getPayPassword());
        smsService.verifySmsCode(cmd.getSmsKey(), cmd.getSmsCode());
        // 余额充足（查询失败按不足处理，fail closed）
        DepositoryClient.Balance balance = depositoryClient.queryBalance(profile.getUserNo());
        if (balance == null || balance.getBalance() == null
                || balance.getBalance().compareTo(amount) < 0) {
            throw new BusinessException(AccountErrorCode.E_130705);
        }
        // 单日累计限额（含待处理与成功，防重复提交刷额度）
        BigDecimal todayUsed = sumTodayWithdraw(profile.getId());
        if (todayUsed.add(amount).compareTo(withdrawMaxAmountPerDay) > 0) {
            throw new BusinessException(AccountErrorCode.E_130706);
        }
        BigDecimal commission = amount.multiply(withdrawFeeRate);

        String requestNo = newRequestNo();
        WithdrawRecord record = new WithdrawRecord()
                .setAccountId(account.getId())
                .setConsumerId(profile.getId())
                .setUserNo(profile.getUserNo())
                .setAmount(amount)
                .setCommission(commission)
                .setCreateDate(LocalDateTime.now())
                .setRequestNo(requestNo)
                .setCallbackStatus(FundConstants.STATUS_PENDING);
        withdrawRecordMapper.insert(record);

        DepositoryClient.Result result = depositoryClient.withdraw(profile.getUserNo(), amount, commission,
                card.getBankCode(), card.getBankName(), card.getCardNumber(), card.getMobile(), requestNo);
        if (result.isSuccess()) {
            record.setCallbackStatus(FundConstants.STATUS_SUCCESS);
            withdrawRecordMapper.updateById(record);
            DepositoryClient.Balance after = depositoryClient.queryBalance(profile.getUserNo());
            recordFlow(account.getId(), FundConstants.BIZ_TYPE_WITHDRAW, amount,
                    FundConstants.DIRECTION_OUT,
                    after == null ? null : after.getBalance(), requestNo);
        } else {
            record.setCallbackStatus(FundConstants.STATUS_FAIL);
            record.setRemark(result.getMessage());
            withdrawRecordMapper.updateById(record);
        }
        return toDTO(record);
    }

    private Account currentAccount(String mobile) {
        Account account = accountMapper.selectOne(new QueryWrapper<Account>().eq("MOBILE", mobile));
        if (account == null) {
            throw new BusinessException(AccountErrorCode.E_130104);
        }
        return account;
    }

    /**
     * 取当前用户资料；不存在或状态异常一律拒绝资金操作。
     */
    private ConsumerDTO currentProfile(String mobile) {
        ConsumerDTO profile = consumerProfileClient.getByMobile(mobile);
        if (profile == null || !StringUtils.hasText(profile.getUserNo())) {
            throw new BusinessException(AccountErrorCode.E_130701);
        }
        if (profile.getStatus() == null || profile.getStatus() != CONSUMER_STATUS_NORMAL) {
            throw new BusinessException(AccountErrorCode.E_130707);
        }
        return profile;
    }

    /**
     * 校验卡属于当前用户名下且可用（卡列表来自用户中心内部查询，已限定该用户）。
     */
    private BankCardDTO matchCard(List<BankCardDTO> cards, String cardNumber) {
        if (!StringUtils.hasText(cardNumber)) {
            throw new BusinessException(AccountErrorCode.E_130702);
        }
        return cards.stream()
                .filter(c -> cardNumber.equals(c.getCardNumber()))
                .filter(c -> c.getStatus() == null || c.getStatus() == CARD_STATUS_IN)
                .findFirst()
                .orElseThrow(() -> new BusinessException(AccountErrorCode.E_130702));
    }

    private BigDecimal requireValidAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(AccountErrorCode.E_130703);
        }
        return amount;
    }

    /**
     * 当日已发起（待处理 + 成功）的提现累计金额。
     */
    private BigDecimal sumTodayWithdraw(Long consumerId) {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        QueryWrapper<WithdrawRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("CONSUMER_ID", consumerId)
                .ge("CREATE_DATE", dayStart)
                .in("CALLBACK_STATUS", FundConstants.STATUS_PENDING, FundConstants.STATUS_SUCCESS);
        BigDecimal sum = BigDecimal.ZERO;
        for (WithdrawRecord item : withdrawRecordMapper.selectList(wrapper)) {
            sum = sum.add(item.getAmount());
        }
        return sum;
    }

    private void recordFlow(Long accountId, String bizType, BigDecimal amount, Integer direction,
                            BigDecimal balanceAfter, String requestNo) {
        try {
            accountFlowService.saveFlow(accountId, bizType, amount, direction, balanceAfter, requestNo,
                    FundConstants.BIZ_TYPE_RECHARGE.equals(bizType) ? "充值" : "提现");
        } catch (Exception e) {
            // 流水写入失败不影响资金结果，但必须留痕便于对账补偿
            log.error("写入账变流水失败：bizNo={}, bizType={}", requestNo, bizType, e);
        }
    }

    private String newRequestNo() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private FundRecordDTO toDTO(RechargeRecord record) {
        FundRecordDTO dto = new FundRecordDTO();
        dto.setId(record.getId());
        dto.setRequestNo(record.getRequestNo());
        dto.setAmount(record.getAmount());
        dto.setStatus(record.getCallbackStatus());
        dto.setCreateDate(record.getCreateDate());
        dto.setRemark(record.getRemark());
        return dto;
    }

    private FundRecordDTO toDTO(WithdrawRecord record) {
        FundRecordDTO dto = new FundRecordDTO();
        dto.setId(record.getId());
        dto.setRequestNo(record.getRequestNo());
        dto.setAmount(record.getAmount());
        dto.setStatus(record.getCallbackStatus());
        dto.setCreateDate(record.getCreateDate());
        dto.setRemark(record.getRemark());
        return dto;
    }
}
