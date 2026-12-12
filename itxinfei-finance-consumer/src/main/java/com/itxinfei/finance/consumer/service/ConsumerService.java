package com.itxinfei.finance.consumer.service;

import com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO;
import com.itxinfei.finance.api.consumer.model.BorrowerDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerRegisterDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerRequest;
import com.itxinfei.finance.api.depository.GatewayRequest;
import com.itxinfei.finance.api.depository.model.DepositoryConsumerResponse;
import com.itxinfei.finance.common.domain.PageVO;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.entity.Consumer;
import com.baomidou.mybatisplus.spring.service.IService;

public interface ConsumerService extends IService<Consumer> {
    /**
     * 检测用户是否存在
     * @param mobile
     * @return
     */
    Integer checkMobile(String mobile);
    /**
     * 用户注册
     * @param consumerRegisterDTO
     * @return
     */
    void register(ConsumerRegisterDTO consumerRegisterDTO);

    /**
    生成开户数据
    @param consumerRequest
    @return
    */
    RestResponse<GatewayRequest> createConsumer(ConsumerRequest consumerRequest);

    /**
     * 更新开户结果
     * @param response
     * @return
     */
    Boolean modifyResult(DepositoryConsumerResponse response);

    /**
     * 通过手机号获取当前用户信息
     * @param mobile
     * @return
     */
    ConsumerDTO getByMobile(String mobile);

    /**
        * 获取借款人基本信息
        * @param id
        * @return
     */
    BorrowerDTO getBorrower(Long id);

    /**
     * 远程调用存管系统获取用户余额信息（含冻结金额）。
     * @param userNo 用户在存管系统的编码
     * @return 余额信息；查询失败返回 null
     */
    BalanceDetailsDTO getBalanceFromDepository(String userNo);

    /**
     * 分页查询借款人列表（管理端）
     * @param mobile   手机号（模糊，可为空）
     * @param userNo   用户编号（精确，可为空）
     * @param status   状态（可为空）
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数，最大 200
     * @return 分页结果
     */
    PageVO<ConsumerDTO> getConsumerPage(String mobile, String userNo,
                                        Integer status, Integer pageNo, Integer pageSize);
}