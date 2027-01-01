package com.itxinfei.finance.depository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <P>
 * 放款确认请求返回信息
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-28
 */
@Data
@Schema(name = "ConfirmRepaymentResponse", description = "放款确认请求返回信息")
public class ConfirmRepaymentResponse extends BaseResponse {

}
