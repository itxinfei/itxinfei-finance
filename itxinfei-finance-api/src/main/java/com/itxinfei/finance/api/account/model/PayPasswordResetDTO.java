package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 支付密码找回（FR-105）：实名信息 + 短信验证码 + 新密码。
 *
 * <p>需求口径为「实名 + 短信重置」：姓名/证件号须与用户中心留档一致，
 * 且须通过短信验证码校验。
 */
@Data
@Schema(name = "PayPasswordResetDTO", description = "支付密码找回信息")
public class PayPasswordResetDTO {

	@Schema(description = "姓名（须与实名留档一致）")
	private String fullname;

	@Schema(description = "证件号（须与实名留档一致）")
	private String idNumber;

	@Schema(description = "短信校验标识（发送验证码后获得）")
	private String smsKey;

	@Schema(description = "短信验证码")
	private String smsCode;

	@Schema(description = "新支付密码（6 位数字）")
	private String password;

	@Schema(description = "确认新支付密码")
	private String confirmPassword;

}
