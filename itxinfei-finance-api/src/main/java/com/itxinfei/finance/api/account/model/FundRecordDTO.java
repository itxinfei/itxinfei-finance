package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值/提现受理结果（FR-107/108）。
 */
@Data
@Schema(name = "FundRecordDTO", description = "充值/提现受理结果")
public class FundRecordDTO {

    @Schema(description = "记录标识")
    private Long id;

    @Schema(description = "请求流水号（幂等键）")
    private String requestNo;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "处理状态 0=待处理 1=成功 2=失败")
    private Integer status;

    @Schema(description = "触发时间")
    private LocalDateTime createDate;

    @Schema(description = "失败原因（失败时返回）")
    private String remark;

}
