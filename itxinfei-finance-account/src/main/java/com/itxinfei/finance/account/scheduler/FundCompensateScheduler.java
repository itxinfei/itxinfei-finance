package com.itxinfei.finance.account.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itxinfei.finance.account.client.DepositoryClient;
import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import com.itxinfei.finance.account.service.FundNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资金记录补偿扫描（FR-107/108，AC3：回调超时主动查询）。
 *
 * <p>扫描超过 {@code fund.compensate.timeout-minutes} 仍为待处理的本地记录，
 * 回查存管处理结果并走与通知一致的幂等更新逻辑；单轮有上限，避免积压时打爆存管。
 */
@Slf4j
@Component
public class FundCompensateScheduler {

    @Value("${fund.compensate.timeout-minutes:5}")
    private long timeoutMinutes;
    @Value("${fund.compensate.max-count:100}")
    private int maxCount;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    @Autowired
    private WithdrawRecordMapper withdrawRecordMapper;
    @Autowired
    private DepositoryClient depositoryClient;
    @Autowired
    private FundNotifyService fundNotifyService;

    @Scheduled(fixedDelayString = "${fund.compensate.interval-ms:300000}", initialDelay = 60000)
    public void compensate() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(timeoutMinutes);
        compensateRecharge(deadline);
        compensateWithdraw(deadline);
    }

    private void compensateRecharge(LocalDateTime deadline) {
        QueryWrapper<RechargeRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("CALLBACK_STATUS", FundConstants.STATUS_PENDING)
                .lt("CREATE_DATE", deadline)
                .last("LIMIT " + maxCount);
        List<RechargeRecord> records = rechargeRecordMapper.selectList(wrapper);
        for (RechargeRecord record : records) {
            try {
                apply(depositoryClient.queryRecord(FundConstants.BIZ_TYPE_RECHARGE, record.getRequestNo()),
                        FundConstants.BIZ_TYPE_RECHARGE, record.getRequestNo());
            } catch (Exception e) {
                log.warn("充值补偿失败：requestNo={}", record.getRequestNo(), e);
            }
        }
    }

    private void compensateWithdraw(LocalDateTime deadline) {
        QueryWrapper<WithdrawRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("CALLBACK_STATUS", FundConstants.STATUS_PENDING)
                .lt("CREATE_DATE", deadline)
                .last("LIMIT " + maxCount);
        List<WithdrawRecord> records = withdrawRecordMapper.selectList(wrapper);
        for (WithdrawRecord record : records) {
            try {
                apply(depositoryClient.queryRecord(FundConstants.BIZ_TYPE_WITHDRAW, record.getRequestNo()),
                        FundConstants.BIZ_TYPE_WITHDRAW, record.getRequestNo());
            } catch (Exception e) {
                log.warn("提现补偿失败：requestNo={}", record.getRequestNo(), e);
            }
        }
    }

    private void apply(DepositoryClient.RecordResult result, String bizType, String requestNo) {
        if (result == null || result.getStatus() == null || result.getStatus() == 0) {
            return;
        }
        int localStatus = result.getStatus() == 1 ? FundConstants.STATUS_SUCCESS : FundConstants.STATUS_FAIL;
        fundNotifyService.applyResult(bizType, requestNo, localStatus,
                result.getStatus() == 1 ? null : "存管对账：处理失败", result.getAmount());
    }
}
