package com.itxinfei.finance.api.consumer;

import com.itxinfei.finance.api.consumer.model.*;
import com.itxinfei.finance.api.depository.GatewayRequest;
import com.itxinfei.finance.common.domain.PageVO;
import com.itxinfei.finance.common.domain.RestResponse;

/**
 * 用户中心接口API
 */
public interface ConsumerAPI {

    /**
     * 用户注册  保存用户信息
     * @param consumerRegisterDTO
     * @return
     */
   RestResponse register(ConsumerRegisterDTO consumerRegisterDTO);

    /**
     * 生成开户请求数据
     * @param consumerRequest 开户信息
     * @return
     */
    RestResponse<GatewayRequest> createConsumer(ConsumerRequest consumerRequest);


    /**
     * 获得当前登录用户
     * @return
     */
    RestResponse<ConsumerDTO> getCurrConsumer(String mobile);

    /**
      * 获取当前登录用户
        * @return
    */
    RestResponse<ConsumerDTO> getMyConsumer();

    /**
  * 获取借款人用户信息
  * @param id
  * @return
  */
 RestResponse<BorrowerDTO> getBorrower(Long id);

 /**
  * 获取借款人用户信息-供微服务访问
  * @param id 用户标识
  * @return
  */
 RestResponse<BorrowerDTO> getBorrowerMobile(Long id);


    /**
     获取当前登录用户余额信息
     @param userNo 用户编码
     @return
     */
    RestResponse<BalanceDetailsDTO> getBalance(String userNo);

 /**
  * 获取当前登录用户余额信息
  * @return
  */
 RestResponse<BalanceDetailsDTO> getMyBalance();

    /**
     * 分页查询借款人列表（管理端）
     *
     * @param mobile   手机号（模糊，可为空）
     * @param userNo   用户编号（精确，可为空）
     * @param status   状态（可为空）
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数，最大 200
     * @return 分页结果
     */
    RestResponse<PageVO<ConsumerDTO>> getConsumerPage(String mobile, String userNo,
                                                       Integer status, Integer pageNo, Integer pageSize);

}
