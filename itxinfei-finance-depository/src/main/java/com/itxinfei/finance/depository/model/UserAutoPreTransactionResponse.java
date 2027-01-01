package com.itxinfei.finance.depository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <P>
 * 预授权处理返回信息
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-24
 */
@Data
@Schema(name = "UserAutoPreTransactionResponse", description = "预授权处理返回信息")
public class UserAutoPreTransactionResponse extends BaseResponse {

	@Schema(description = "预处理业务类型")
	private String bizType;
}
