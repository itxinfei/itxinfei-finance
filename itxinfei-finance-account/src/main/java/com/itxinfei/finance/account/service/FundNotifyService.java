package com.itxinfei.finance.account.service;

import java.math.BigDecimal;

/**
 * 银行存管异步通知处理（FR-107/108）。
 *
 * <p>消费存管发往 {@code TP_GATEWAY_NOTIFY} 的充值/提现结果通知，按请求流水号幂等更新本地记录与流水。
 */
public interface FundNotifyService {

    /**
     * 处理一条通知消息。
     * @param bizType     业务类型：{@link com.itxinfei.finance.account.common.FundConstants#BIZ_TYPE_RECHARGE}/{@link com.itxinfei.finance.account.common.FundConstants#BIZ_TYPE_WITHDRAW}
     * @param jsonMessage 通知原始报文（JSON）
     */
    void handle(String bizType, String jsonMessage);

    /**
     * 按已知处理结果更新本地记录与流水（通知消费与补偿扫描共用，同一幂等口径）。
     * @param bizType       业务类型
     * @param requestNo     请求流水号
     * @param localStatus   本地状态：0=待处理 1=成功 2=失败
     * @param reason        失败原因（成功时可为 null）
     * @param balance       存管余额快照（可为 null）
     */
    void applyResult(String bizType, String requestNo, int localStatus, String reason, BigDecimal balance);
}
