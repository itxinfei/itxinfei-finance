package com.itxinfei.finance.consumer.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO;
import com.itxinfei.finance.api.consumer.model.BankCardBindDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.CardVerifyResultDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.StatusCode;
import com.itxinfei.finance.consumer.common.ConsumerErrorCode;
import com.itxinfei.finance.consumer.common.SecurityUtil;
import com.itxinfei.finance.consumer.depository.BalanceQueryClient;
import com.itxinfei.finance.consumer.entity.BankCard;
import com.itxinfei.finance.consumer.entity.Consumer;
import com.itxinfei.finance.consumer.mapper.BankCardMapper;
import com.itxinfei.finance.consumer.mapper.ConsumerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 银行卡服务实现（FR-104）。
 */
@Service
public class BankCardServiceImpl extends ServiceImpl<BankCardMapper, BankCard> implements BankCardService {

    /** 每人最多绑卡数量（AC3） */
    private static final int MAX_CARDS_PER_USER = 3;

    private static final String VERIFY_CHANNEL_LOCAL = "LOCAL";

    @Autowired
    private ConsumerMapper consumerMapper;

    @Autowired
    private BalanceQueryClient balanceQueryClient;

    @Override
    public BankCardDTO getByCardNumber(String cardNumber) {
        return convert(getOne(new QueryWrapper<BankCard>().lambda()
                .eq(BankCard::getCardNumber, cardNumber)));
    }

    @Override
    public BankCardDTO getByConsumerId(Long consumerId) {
        return convert(getOne(new QueryWrapper<BankCard>().lambda()
                .eq(BankCard::getConsumerId, consumerId)));
    }

    @Override
    public List<BankCardDTO> listByConsumerId(Long consumerId) {
        return list(new QueryWrapper<BankCard>().lambda()
                        .eq(BankCard::getConsumerId, consumerId)
                        .orderByAsc(BankCard::getId)).stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    @Override
    public BankCardDTO getMyCardByNumber(String cardNumber) {
        Consumer consumer = currentConsumer();
        if (consumer == null) {
            return null;
        }
        return convertMasked(getOne(new QueryWrapper<BankCard>().lambda()
                .eq(BankCard::getConsumerId, consumer.getId())
                .eq(BankCard::getCardNumber, cardNumber)));
    }

    @Override
    public CardVerifyResultDTO verify(BankCardBindDTO bindDTO) {
        if (bindDTO == null || isBlank(bindDTO.getCardNumber()) || isBlank(bindDTO.getMobile())) {
            return CardVerifyResultDTO.reject(VERIFY_CHANNEL_LOCAL, "卡号或预留手机号缺失");
        }
        if (!isValidCardNumber(bindDTO.getCardNumber())) {
            return CardVerifyResultDTO.reject(VERIFY_CHANNEL_LOCAL, "卡号格式校验未通过");
        }
        Consumer consumer = currentConsumer();
        if (consumer == null) {
            return CardVerifyResultDTO.reject(VERIFY_CHANNEL_LOCAL, "无法识别当前账户");
        }
        if (!bindDTO.getMobile().equals(consumer.getMobile())) {
            return CardVerifyResultDTO.reject(VERIFY_CHANNEL_LOCAL, "银行预留手机号与账户绑定手机号不一致");
        }
        if (isBlank(consumer.getFullname())) {
            return CardVerifyResultDTO.reject(VERIFY_CHANNEL_LOCAL, "账户未完成实名，无法绑卡");
        }
        return CardVerifyResultDTO.pass(VERIFY_CHANNEL_LOCAL,
                "本地规则校验通过；真实四要素核验需接入银行通道");
    }

    @Override
    public BankCardDTO bind(BankCardBindDTO bindDTO) {
        if (bindDTO == null) {
            throw new BusinessException(ConsumerErrorCode.E_140605);
        }
        if (!isValidCardNumber(bindDTO.getCardNumber())) {
            throw new BusinessException(ConsumerErrorCode.E_140605);
        }
        Consumer consumer = currentConsumer();
        if (consumer == null) {
            throw new BusinessException(ConsumerErrorCode.E_140605, "无法识别当前账户");
        }
        if (!bindDTO.getMobile().equals(consumer.getMobile())) {
            throw new BusinessException(ConsumerErrorCode.E_140605, "银行预留手机号必须与账户绑定手机号一致");
        }
        List<BankCard> boundCards = list(new QueryWrapper<BankCard>().lambda()
                .eq(BankCard::getConsumerId, consumer.getId())
                .eq(BankCard::getStatus, StatusCode.STATUS_IN.getCode()));
        if (boundCards.stream().anyMatch(card -> card.getCardNumber().equals(bindDTO.getCardNumber()))) {
            throw new BusinessException(ConsumerErrorCode.E_140606);
        }
        if (boundCards.size() >= MAX_CARDS_PER_USER) {
            throw new BusinessException(ConsumerErrorCode.E_140603);
        }
        BankCard bankCard = new BankCard();
        bankCard.setConsumerId(consumer.getId());
        bankCard.setBankCode(bindDTO.getBankCode());
        bankCard.setBankName(bindDTO.getBankName());
        bankCard.setCardNumber(bindDTO.getCardNumber());
        bankCard.setMobile(bindDTO.getMobile());
        bankCard.setStatus(StatusCode.STATUS_IN.getCode());
        save(bankCard);

        consumer.setIsBindCard(StatusCode.STATUS_IN.getCode());
        consumerMapper.updateById(consumer);
        return convertMasked(bankCard);
    }

    @Override
    public void unbind(Long id) {
        BankCard bankCard = getById(id);
        if (bankCard == null) {
            throw new BusinessException(ConsumerErrorCode.E_140601);
        }
        Consumer consumer = currentConsumer();
        if (consumer == null) {
            throw new BusinessException(ConsumerErrorCode.E_140601, "无法识别当前账户");
        }
        if (!bankCard.getConsumerId().equals(consumer.getId())) {
            throw new BusinessException(ConsumerErrorCode.E_140602);
        }
        assertNoFrozenFunds(consumer.getUserNo());

        removeById(id);
        long remaining = count(new QueryWrapper<BankCard>().lambda()
                .eq(BankCard::getConsumerId, consumer.getId())
                .eq(BankCard::getStatus, StatusCode.STATUS_IN.getCode()));
        if (remaining == 0 && Integer.valueOf(StatusCode.STATUS_IN.getCode()).equals(consumer.getIsBindCard())) {
            consumer.setIsBindCard(StatusCode.STATUS_OUT.getCode());
            consumerMapper.updateById(consumer);
        }
    }

    /**
     * AC4：存在冻结资金则拒绝解绑（fail closed：余额查询失败按无冻结处理会放过风险操作，
     * 因此查询失败一律拒绝并提示稍后重试）。
     * @param userNo 用户在存管系统的编码
     */
    private void assertNoFrozenFunds(String userNo) {
        BalanceDetailsDTO balance = balanceQueryClient.getBalance(userNo);
        if (balance == null) {
            throw new BusinessException(ConsumerErrorCode.E_140604, "冻结资金查询失败，请稍后重试");
        }
        BigDecimal freezeAmount = balance.getFreezeAmount() == null ? BigDecimal.ZERO : balance.getFreezeAmount();
        if (freezeAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(ConsumerErrorCode.E_140604);
        }
    }

    /**
     * 卡号 Luhn 校验（ISO/IEC 7812）。
     * @param cardNumber 卡号
     * @return 是否合法
     */
    private boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("\\d{12,19}")) {
            return false;
        }
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = cardNumber.charAt(i) - '0';
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private Consumer currentConsumer() {
        String mobile = SecurityUtil.getUser().getMobile();
        if (mobile == null) {
            return null;
        }
        return consumerMapper.selectOne(new QueryWrapper<Consumer>().lambda().eq(Consumer::getMobile, mobile));
    }

    /** 内部转换：保留明文，供开户判重等内部业务使用。 */
    private BankCardDTO convert(BankCard entity) {
        if (entity == null) {
            return null;
        }
        BankCardDTO dto = new BankCardDTO();
        dto.setId(entity.getId());
        dto.setConsumerId(entity.getConsumerId());
        dto.setBankCode(entity.getBankCode());
        dto.setBankName(entity.getBankName());
        dto.setCardNumber(entity.getCardNumber());
        dto.setMobile(entity.getMobile());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    /** 对外转换：卡号与预留手机号脱敏。 */
    private BankCardDTO convertMasked(BankCard entity) {
        BankCardDTO dto = convert(entity);
        if (dto == null) {
            return null;
        }
        dto.setCardNumber(maskCardNumber(dto.getCardNumber()));
        dto.setMobile(maskMobile(dto.getMobile()));
        return dto;
    }

    /** 卡号脱敏：仅保留后 4 位。 */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    /** 手机号脱敏：保留前 3 后 4。 */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

}
