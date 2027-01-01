package com.itxinfei.finance.depository.interceptor;





import com.itxinfei.finance.depository.common.domain.RemoteReturnCode;


import com.itxinfei.finance.depository.common.util.EncryptUtil;


import com.itxinfei.finance.common.util.RSAUtil;


import com.itxinfei.finance.depository.common.util.ResponseUtil;


import com.itxinfei.finance.depository.model.BaseResponse;


import com.itxinfei.finance.depository.model.DepositoryResponse;


import com.itxinfei.finance.depository.service.ConfigService;


import com.alibaba.fastjson2.JSON;


import com.alibaba.fastjson2.JSONException;


import lombok.extern.slf4j.Slf4j;


import org.apache.commons.lang3.StringUtils;


import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.stereotype.Component;


import org.springframework.web.servlet.HandlerInterceptor;





import jakarta.servlet.http.HttpServletRequest;


import jakarta.servlet.http.HttpServletResponse;








/**


 * <P>


 * 统一拦截P2P平台请求数据验签


 * </p>


 *


 * @author itxinfei（心飞为你飞）


 * @since 2019-05-23


 */


@Slf4j


@Component


public class VerificationInterceptor implements HandlerInterceptor {





	@Autowired


	private ConfigService configService;





	@Override


	public boolean preHandle(HttpServletRequest httpRequest, HttpServletResponse httpResponse, Object handler) {


		String serviceName = httpRequest.getParameter("serviceName");


		String platformNo = httpRequest.getParameter("platformNo");


		String signature = httpRequest.getParameter("signature");


		String reqData = httpRequest.getParameter("reqData");





		BaseResponse baseResponse = new BaseResponse();





		//校验参数是否为空


		if (StringUtils.isBlank(serviceName) || StringUtils.isBlank(platformNo) || StringUtils.isBlank(reqData)


				|| StringUtils.isBlank(signature)) {


			baseResponse.setResp(RemoteReturnCode.PARAM_FAIL);


			ResponseUtil.responseOut(httpResponse, JSON.toJSONString(new DepositoryResponse<>(baseResponse)));


			return false;


		}





		//校验reqData格式


		try {


			JSON.parse(EncryptUtil.decodeUTF8StringBase64(reqData));


		} catch (JSONException e) {


			log.warn(e.getMessage(), e);


			baseResponse.setResp(RemoteReturnCode.PARAM_FAIL);


			ResponseUtil.responseOut(httpResponse, JSON.toJSONString(new DepositoryResponse<>(baseResponse)));


			return false;


		}





		//校验平台签名


		reqData = EncryptUtil.decodeUTF8StringBase64(reqData);


		if (!verifySignature(platformNo, signature, reqData)) {


			baseResponse.setResp(RemoteReturnCode.SIGN_FAIL);


			ResponseUtil.responseOut(httpResponse, JSON.toJSONString(new DepositoryResponse<>(baseResponse)));


			return false;


		}





		return true;


	}





	/**


	 * 验签


	 * @param platformNo


	 * @param signature


	 * @param reqData


	 * @return


	 */


	private boolean verifySignature(String platformNo, String signature, String reqData) {


		//获取P2P平台公钥


		String p2pPublicKey = configService.getP2PPublicKey(platformNo);


		if (StringUtils.isBlank(p2pPublicKey)) {


			return false;


		}


		//验证签名


		return RSAUtil.verify(reqData, signature, p2pPublicKey, "utf-8");


	}


}


