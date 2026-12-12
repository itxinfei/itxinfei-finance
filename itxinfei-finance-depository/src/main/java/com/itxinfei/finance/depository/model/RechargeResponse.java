package com.itxinfei.finance.depository.model;

import com.itxinfei.finance.depository.common.constant.TransactionStatusCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "RechargeResponse", description = "用户充值请求返回信息")
public class RechargeResponse extends BaseResponse {

	@Schema(description = "交易状态")
	private String transactionStatus;

	@Override
	public void setSuccess() {
		super.setSuccess();
		this.transactionStatus = TransactionStatusCode.SUCCESS.getCode();
	}

	@Override
	public void setFailure() {
		super.setFailure();
		this.transactionStatus = TransactionStatusCode.FAIL.getCode();
	}
}
