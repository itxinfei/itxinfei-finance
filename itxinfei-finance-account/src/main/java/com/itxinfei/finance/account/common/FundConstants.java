package com.itxinfei.finance.account.common;

/**
 * 充值/提现口径常量（FR-107/108）。
 *
 * <p>记录表沿用历史列 CALLBACK_STATUS 表达处理状态，语义如下，避免新增列造成两套口径。
 */
public final class FundConstants {

    private FundConstants() {
    }

    /** 待处理。 */
    public static final int STATUS_PENDING = 0;
    /** 成功。 */
    public static final int STATUS_SUCCESS = 1;
    /** 失败。 */
    public static final int STATUS_FAIL = 2;

    /** 业务类型：充值。 */
    public static final String BIZ_TYPE_RECHARGE = "RECHARGE";
    /** 业务类型：提现。 */
    public static final String BIZ_TYPE_WITHDRAW = "WITHDRAW";

    /** 方向：收入。 */
    public static final int DIRECTION_IN = 1;
    /** 方向：支出。 */
    public static final int DIRECTION_OUT = -1;
}
