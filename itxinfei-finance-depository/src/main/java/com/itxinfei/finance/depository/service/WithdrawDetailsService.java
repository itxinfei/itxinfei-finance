package com.itxinfei.finance.depository.service;

import com.itxinfei.finance.depository.entity.WithdrawDetails;
import com.itxinfei.finance.depository.model.RechargeRequest;
import com.itxinfei.finance.depository.model.RechargeResponse;
import com.itxinfei.finance.depository.model.WithdrawRequest;
import com.itxinfei.finance.depository.model.WithdrawResponse;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 用户余额明细表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-13
 */
public interface WithdrawDetailsService extends IService<WithdrawDetails> {

    /**
     * 用户提现
     * @param withdrawRequest
     * @return
     */
    WithdrawResponse withDraw(WithdrawRequest withdrawRequest);

    /**
     * 按请求流水号查询提现结果（供平台补偿对账）。
     * @param requestNo 请求流水号
     * @return 提现记录；不存在返回 null
     */
    WithdrawDetails selectByRequestNo(String requestNo);

}
