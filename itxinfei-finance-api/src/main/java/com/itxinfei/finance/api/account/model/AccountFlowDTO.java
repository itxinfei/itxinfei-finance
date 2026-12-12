package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户账变流水（FR-106）。
 */
@Data
@Schema(name = "AccountFlowDTO", description = "账户账变流水")
public class AccountFlowDTO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "账户标识")
    private Long accountId;

    @Schema(description = "业务类型 RECHARGE/WITHDRAW/TENDER/FREEZE/REPAY/INCOME 等")
    private String bizType;

    @Schema(description = "变动金额")
    private BigDecimal amount;

    @Schema(description = "方向 1=收入 -1=支出")
    private Integer direction;

    @Schema(description = "变动后余额快照")
    private BigDecimal balanceAfter;

    @Schema(description = "业务流水号")
    private String bizNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createDate;
}
