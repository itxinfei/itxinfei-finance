package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 充值命令（FR-107）。
 *
 * <p>口径：仅限本人已绑定银行卡（BR-W01），支付密码走 FR-105 校验。
 */
@Data
@Schema(name = "RechargeCmdDTO", description = "充值命令")
public class RechargeCmdDTO {

    @Schema(description = "银行卡号（须为本人已绑定卡）")
    private String cardNumber;

    @Schema(description = "充值金额（正数）")
    private BigDecimal amount;

    @Schema(description = "支付密码")
    private String payPassword;

}
