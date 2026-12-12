package com.itxinfei.finance.account.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 提现记录表（FR-108）
 * </p>
 *
 * <p>沿用历史列结构；CALLBACK_STATUS 语义见 {@link com.itxinfei.finance.account.common.FundConstants}。</p>
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("withdraw_record")
public class WithdrawRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId("ID")
    private Long id;

    /**
     * 账户 ID（本域账户表主键，用于账变流水关联）
     */
    @TableField("ACCOUNT_ID")
    private Long accountId;

    /**
     * 用户标识
     */
    @TableField("CONSUMER_ID")
    private Long consumerId;

    /**
     * 用户编码，存管系统标识
     */
    @TableField("USER_NO")
    private String userNo;

    /**
     * 金额
     */
    @TableField("AMOUNT")
    private BigDecimal amount;

    /**
     * 平台佣金（BR-W04 待定，默认 0）
     */
    @TableField("COMMISSION")
    private BigDecimal commission;

    /**
     * 触发时间
     */
    @TableField("CREATE_DATE")
    private LocalDateTime createDate;

    /**
     * 请求流水号（幂等键）
     */
    @TableField("REQUEST_NO")
    private String requestNo;

    /**
     * 处理状态 0=待处理 1=成功 2=失败
     */
    @TableField("CALLBACK_STATUS")
    private Integer callbackStatus;

    /**
     * 失败原因（失败时写入）
     */
    @TableField("REMARK")
    private String remark;
}
