package com.itxinfei.finance.depository.interceptor;





import com.itxinfei.finance.common.util.RSAUtil;


import com.itxinfei.finance.depository.common.util.ResponseUtil;


import com.itxinfei.finance.depository.entity.RequestDetails;


import com.itxinfei.finance.depository.service.RequestDetailsService;


import com.alibaba.fastjson2.JSON;


import com.alibaba.fastjson2.JSONObject;


import lombok.extern.slf4j.Slf4j;


import org.apache.commons.lang3.StringUtils;


import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.beans.factory.annotation.Value;


import org.springframework.stereotype.Component;


import org.springframework.web.servlet.HandlerInterceptor;





import jakarta.servlet.http.HttpServletRequest;


import jakarta.servlet.http.HttpServletResponse;





/**


 * <P>


 * 统一拦截本地请求信息


 * </p>


 *


 * @author itxinfei（心飞为你飞）


 * @since 2019-05-29


 */


@Slf4j


@Component


public class LocalRequestInterceptor implements HandlerInterceptor {





	@Value("${depository.privateKey}")


	private


	String depositoryPrivateKey;





	@Autowired


	private RequestDetailsService requestDetailsService;





	@Override


	public boolean preHandle(HttpServletRequest httpRequest, HttpServletResponse httpResponse, Object handler)


			throws Exception {


		RequestDetails requestDetails = requestDetailsService.getByRequestNo(httpRequest.getParameter("requestNo"));


		//请求已被处理，直接返回处理结果


		if (requestDetails != null && StringUtils.isNotBlank(requestDetails.getResponseData())) {


			JSONObject responseJSON = new JSONObject();


			responseJSON.put("respData", JSON.parseObject(requestDetails.getResponseData()));


			responseJSON


					.put("signature", RSAUtil.sign(requestDetails.getResponseData(), depositoryPrivateKey, "utf-8"));


			ResponseUtil.responseOut(httpResponse, responseJSON.toJSONString());


			return false;


		}





		return true;


	}





}


