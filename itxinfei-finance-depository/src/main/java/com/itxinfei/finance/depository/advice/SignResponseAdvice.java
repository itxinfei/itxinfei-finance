package com.itxinfei.finance.depository.advice;

import com.itxinfei.finance.common.util.RSAUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.AbstractMappingJacksonResponseBodyAdvice;

/**
 * <P>
 * 统一拦截返回数据进行签名
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-23
 */
@ControllerAdvice
public class SignResponseAdvice extends AbstractMappingJacksonResponseBodyAdvice {

	@Value("${depository.privateKey}")
	private String depositoryPrivateKey;

	@Override
	public boolean supports(MethodParameter methodParameter, Class aClass) {
		return true;
	}

	@Override
	protected void beforeBodyWriteInternal(MappingJacksonValue mappingJacksonValue, MediaType mediaType,
			MethodParameter methodParameter, ServerHttpRequest serverHttpRequest,
			ServerHttpResponse serverHttpResponse) {
		if (serverHttpRequest.getURI().getPath().contains("swagger")) {
			return;
		}
		JSONObject body  = JSON.parseObject(JSON.toJSONString(mappingJacksonValue.getValue()));
		if (body != null && StringUtils.isNotBlank(body.getString("respData"))) {
			String signature = RSAUtil.sign(body.getString("respData"), depositoryPrivateKey, "utf-8");
			body.put("signature", signature);
			mappingJacksonValue.setValue(body);
		}
	}
}
