package com.itxinfei.finance.api.account.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 支付密码设置/修改命令（FR-105）。
 *
 * <p>首次设置只需 password + confirmPassword；修改时另需 oldPassword。
 */
@Data
@Schema(name = "PayPasswordCmdDTO", description = "支付密码设置/修改信息")
public class PayPasswordCmdDTO {

	@Schema(description = "原支付密码（修改时必填）")
	private String oldPassword;

	@Schema(description = "新支付密码（6 位数字）")
	private String password;

	@Schema(description = "确认新支付密码")
	private String confirmPassword;

}
