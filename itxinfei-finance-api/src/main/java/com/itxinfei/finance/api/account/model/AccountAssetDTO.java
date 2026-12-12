package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 账户资产总览（FR-106）。
 *
 * <p>口径说明：平台不接触资金，真实可用余额以银行存管为准；此处金额为平台侧账变流水的
 * 本地汇总（累计收入 / 累计支出 / 最近一次变动后余额快照），用于对账与展示，不代表存管实时余额。</p>
 */
@Data
@Schema(name = "AccountAssetDTO", description = "账户资产总览")
public class AccountAssetDTO {

    @Schema(description = "账户标识")
    private Long accountId;

    @Schema(description = "累计收入（账变流水 DIRECTION=1 合计）")
    private BigDecimal totalIncome;

    @Schema(description = "累计支出（账变流水 DIRECTION=-1 合计绝对值）")
    private BigDecimal totalExpense;

    @Schema(description = "最近一次变动后的余额快照")
    private BigDecimal balanceAfter;

    @Schema(description = "账变流水条数")
    private Long flowCount;
}
