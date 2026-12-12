package com.itxinfei.finance.account.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 存管异步通知处理实现。
 *
 * <p>幂等口径（AC2）：以请求流水号为键，已成功的记录直接忽略；失败/成功状态只在「待处理」时落库一次。
 * 通知报文为存管 RechargeResponse/WithdrawResponse 的 JSON：requestNo、userNo、status（1=成功 2=失败 0=待处理）、respMsg、balance。
 */
@Slf4j
@Service
public class FundNotifyServiceImpl implements FundNotifyService {

    /** 存管成功码。 */
    private static final Integer DEPOSITORY_STATUS_SUCCESS = 1;
    /** 存管失败码。 */
    private static final Integer DEPOSITORY_STATUS_FAIL = 2;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    @Autowired
    private WithdrawRecordMapper withdrawRecordMapper;
    @Autowired
    private AccountFlowService accountFlowService;

    @Override
    public void handle(String bizType, String jsonMessage) {
        if (!StringUtils.hasText(jsonMessage)) {
            return;
        }
        JSONObject message;
        try {
            message = JSON.parseObject(jsonMessage);
        } catch (Exception e) {
            log.warn("存管通知报文解析失败：{}", jsonMessage);
            return;
        }
        // 兼容存管两种报文形态：直发业务 JSON；或 rocketmq-spring 的 Message 包装
        // （body 为 {"payload":"{...}","headers":{...}}）。包装形态下 requestNo 在内层 payload。
        if (message.getString("requestNo") == null && StringUtils.hasText(message.getString("payload"))) {
            try {
                message = JSON.parseObject(message.getString("payload"));
            } catch (Exception e) {
                log.warn("存管通知内层 payload 解析失败：{}", jsonMessage);
                return;
            }
        }
        String requestNo = message.getString("requestNo");
        if (!StringUtils.hasText(requestNo)) {
            log.warn("存管通知缺少请求流水号，忽略：{}", jsonMessage);
            return;
        }
        Integer status = message.getInteger("status");
        if (status == null) {
            status = parseTransactionStatus(message);
        }
        if (DEPOSITORY_STATUS_SUCCESS.equals(status)) {
            applyResult(bizType, requestNo, FundConstants.STATUS_SUCCESS,
                    message.getString("respMsg"), message.getBigDecimal("balance"));
        } else if (DEPOSITORY_STATUS_FAIL.equals(status)) {
            applyResult(bizType, requestNo, FundConstants.STATUS_FAIL,
                    message.getString("respMsg"), message.getBigDecimal("balance"));
        } else {
            log.info("存管通知为待处理状态，等待补偿扫描：bizType={}, requestNo={}", bizType, requestNo);
        }
    }

    /**
     * 兼容存管两种状态表达：顶层 status，或 transactionStatus=SUCCESS。
     */
    private Integer parseTransactionStatus(JSONObject message) {
        String txStatus = message.getString("transactionStatus");
        if ("SUCCESS".equalsIgnoreCase(txStatus)) {
            return DEPOSITORY_STATUS_SUCCESS;
        }
        if ("FAIL".equalsIgnoreCase(txStatus)) {
            return DEPOSITORY_STATUS_FAIL;
        }
        return null;
    }

    @Override
    public void applyResult(String bizType, String requestNo, int localStatus, String reason, BigDecimal balance) {
        boolean recharge = FundConstants.BIZ_TYPE_RECHARGE.equals(bizType);
        Long accountId = resolveAccountId(bizType, requestNo);

        if (recharge) {
            RechargeRecord record = rechargeRecordMapper.selectOne(
                    new QueryWrapper<RechargeRecord>().eq("REQUEST_NO", requestNo));
            if (record == null) {
                log.warn("存管充值通知未找到本地记录，忽略：requestNo={}", requestNo);
                return;
            }
            if (record.getCallbackStatus() != null
                    && record.getCallbackStatus() != FundConstants.STATUS_PENDING) {
                log.info("充值记录已处理，重复通知忽略：requestNo={}, status={}", requestNo, record.getCallbackStatus());
                return;
            }
            record.setCallbackStatus(localStatus);
            if (FundConstants.STATUS_FAIL == localStatus) {
                record.setRemark(reason);
            }
            rechargeRecordMapper.updateById(record);
        } else {
            WithdrawRecord record = withdrawRecordMapper.selectOne(
                    new QueryWrapper<WithdrawRecord>().eq("REQUEST_NO", requestNo));
            if (record == null) {
                log.warn("存管提现通知未找到本地记录，忽略：requestNo={}", requestNo);
                return;
            }
            if (record.getCallbackStatus() != null
                    && record.getCallbackStatus() != FundConstants.STATUS_PENDING) {
                log.info("提现记录已处理，重复通知忽略：requestNo={}, status={}", requestNo, record.getCallbackStatus());
                return;
            }
            record.setCallbackStatus(localStatus);
            if (FundConstants.STATUS_FAIL == localStatus) {
                record.setRemark(reason);
            }
            withdrawRecordMapper.updateById(record);
        }

        // 流水幂等写入：saveFlow 自身按 BIZ_NO 唯一约束去重
        if (accountId != null && FundConstants.STATUS_SUCCESS == localStatus) {
            String remark = recharge ? "充值" : "提现";
            accountFlowService.saveFlow(accountId, bizType, resolveAmount(bizType, requestNo),
                    recharge ? FundConstants.DIRECTION_IN : FundConstants.DIRECTION_OUT,
                    balance, requestNo, remark);
        }
    }

    /**
     * 从本地记录取账户 ID；记录不存在或未回填时返回 null（流水缺失由补偿任务兜底）。
     */
    private Long resolveAccountId(String bizType, String requestNo) {
        if (FundConstants.BIZ_TYPE_RECHARGE.equals(bizType)) {
            RechargeRecord record = rechargeRecordMapper.selectOne(
                    new QueryWrapper<RechargeRecord>().eq("REQUEST_NO", requestNo));
            return record == null ? null : record.getAccountId();
        }
        WithdrawRecord record = withdrawRecordMapper.selectOne(
                new QueryWrapper<WithdrawRecord>().eq("REQUEST_NO", requestNo));
        return record == null ? null : record.getAccountId();
    }

    private BigDecimal resolveAmount(String bizType, String requestNo) {
        if (FundConstants.BIZ_TYPE_RECHARGE.equals(bizType)) {
            RechargeRecord record = rechargeRecordMapper.selectOne(
                    new QueryWrapper<RechargeRecord>().eq("REQUEST_NO", requestNo));
            return record == null ? BigDecimal.ZERO : record.getAmount();
        }
        WithdrawRecord record = withdrawRecordMapper.selectOne(
                new QueryWrapper<WithdrawRecord>().eq("REQUEST_NO", requestNo));
        return record == null ? BigDecimal.ZERO : record.getAmount();
    }
}
