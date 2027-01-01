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
 * 账户账变流水表（FR-106）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("account_flow")
public class AccountFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId("ID")
    private Long id;

    /**
     * 账户标识
     */
    @TableField("ACCOUNT_ID")
    private Long accountId;

    /**
     * 业务类型 RECHARGE/WITHDRAW/TENDER/FREEZE/REPAY/INCOME 等
     */
    @TableField("BIZ_TYPE")
    private String bizType;

    /**
     * 变动金额
     */
    @TableField("AMOUNT")
    private BigDecimal amount;

    /**
     * 方向 1=收入 -1=支出
     */
    @TableField("DIRECTION")
    private Integer direction;

    /**
     * 变动后余额快照
     */
    @TableField("BALANCE_AFTER")
    private BigDecimal balanceAfter;

    /**
     * 业务流水号（幂等键）
     */
    @TableField("BIZ_NO")
    private String bizNo;

    /**
     * 备注
     */
    @TableField("REMARK")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("CREATE_DATE")
    private LocalDateTime createDate;
}
