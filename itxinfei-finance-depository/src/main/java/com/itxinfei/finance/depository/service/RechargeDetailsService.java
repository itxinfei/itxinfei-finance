package com.itxinfei.finance.depository.service;

import com.itxinfei.finance.depository.entity.RechargeDetails;
import com.itxinfei.finance.depository.model.RechargeRequest;
import com.itxinfei.finance.depository.model.RechargeResponse;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 充值记录表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-13
 */
public interface RechargeDetailsService extends IService<RechargeDetails> {

	/**
	 * 用户充值
	 * @param rechargeRequest
	 * @return
	 */
	RechargeResponse recharge(RechargeRequest rechargeRequest);

	/**
	 * 按请求流水号查询充值结果（供平台补偿对账）。
	 * @param requestNo 请求流水号
	 * @return 充值记录；不存在返回 null
	 */
	RechargeDetails selectByRequestNo(String requestNo);

}
