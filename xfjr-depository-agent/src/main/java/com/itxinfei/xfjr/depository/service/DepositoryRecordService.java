package com.itxinfei.xfjr.depository.service;

import com.itxinfei.xfjr.api.consumer.model.ConsumerRequest;
import com.itxinfei.xfjr.api.depository.GatewayRequest;
import com.itxinfei.xfjr.api.depository.model.*;
import com.itxinfei.xfjr.api.transaction.model.ModifyProjectStatusDTO;
import com.itxinfei.xfjr.api.transaction.model.ProjectDTO;
import com.itxinfei.xfjr.depository.entity.DepositoryRecord;
import com.baomidou.mybatisplus.spring.service.IService;

public interface DepositoryRecordService extends IService<DepositoryRecord> {
    /**
     * 开通存管账户
     * @param consumerRequest 开户信息
     * @return
     */
    GatewayRequest createConsumer(ConsumerRequest consumerRequest);

    /**
     * 根据请求流水号更新请求状态（同步更新旧 REQUEST_STATUS 与新 STATUS 口径）
     * @param requestNo 请求流水号
     * @param requestsStatus 旧口径状态码（StatusCode.STATUS_IN/STATUS_FAIL）
     * @return 是否更新成功
     */
    Boolean modifyRequestStatus(String requestNo, Integer requestsStatus);

    /**
     * 存管异步通知留痕（I-12）：记录回调原始报文、来源与时间，供对账追溯。
     * 失败不影响主流程（仅告警），避免留痕异常把回调挡回存管侧重试。
     *
     * @param requestNo   请求流水号
     * @param serviceName 存管接口名
     * @param platformNo  平台编号
     * @param reqPayload  回调原始报文
     */
    void saveNotifyLog(String requestNo, String serviceName, String platformNo, String reqPayload);

    /**
        * 保存标的
        * @param projectDTO
        * @return
        */
    DepositoryResponseDTO<DepositoryBaseResponse> createProject(ProjectDTO
                                                                        projectDTO);

    /**
     * 投标预处理
     * @param userAutoPreTransactionRequest
     * @return
     */
    DepositoryResponseDTO<DepositoryBaseResponse>
    userAutoPreTransaction(UserAutoPreTransactionRequest   userAutoPreTransactionRequest);

    /**
       * 审核满标放款
        * @param loanRequest
        * @return
        */
    DepositoryResponseDTO<DepositoryBaseResponse> confirmLoan(LoanRequest  loanRequest);

    /**
     * 修改标的状态
     * @param modifyProjectStatusDTO
     * @return
     */
    DepositoryResponseDTO<DepositoryBaseResponse>
    modifyProjectStatus(ModifyProjectStatusDTO modifyProjectStatusDTO);

    /**
        * 还款确认
        * @param repaymentRequest
        * @return
        */
    DepositoryResponseDTO<DepositoryBaseResponse> confirmRepayment(RepaymentRequest
                                                                           repaymentRequest);
}
