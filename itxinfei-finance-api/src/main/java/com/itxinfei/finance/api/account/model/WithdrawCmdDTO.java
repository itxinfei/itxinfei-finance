package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现命令（FR-108）。
 *
 * <p>口径：仅限本人已绑定银行卡（BR-W02），支付密码 + 短信验证码双重验证；
 * 限额与手续费规则见 BR-W04/W05（当前为可配置默认值，待产品确认）。
 */
@Data
@Schema(name = "WithdrawCmdDTO", description = "提现命令")
public class WithdrawCmdDTO {

    @Schema(description = "银行卡号（须为本人已绑定卡）")
    private String cardNumber;

    @Schema(description = "提现金额（正数）")
    private BigDecimal amount;

    @Schema(description = "支付密码")
    private String payPassword;

    @Schema(description = "短信校验标识（发送验证码后获得）")
    private String smsKey;

    @Schema(description = "短信验证码")
    private String smsCode;

}
