package com.itxinfei.finance.depository.service;



import com.itxinfei.finance.api.consumer.model.ConsumerRequest;

import com.itxinfei.finance.api.depository.GatewayRequest;

import com.itxinfei.finance.api.depository.model.*;

import com.itxinfei.finance.api.transaction.model.ModifyProjectStatusDTO;

import com.itxinfei.finance.api.transaction.model.ProjectDTO;

import com.itxinfei.finance.common.cache.Cache;

import com.itxinfei.finance.common.domain.BusinessException;

import com.itxinfei.finance.common.domain.PreprocessBusinessTypeCode;

import com.itxinfei.finance.common.domain.StatusCode;

import com.itxinfei.finance.common.util.EncryptUtil;

import com.itxinfei.finance.common.util.RSAUtil;

import com.itxinfei.finance.depository.common.constant.DepositoryErrorCode;

import com.itxinfei.finance.depository.common.constant.DepositoryRequestTypeCode;

import com.itxinfei.finance.depository.entity.DepositoryNotifyLog;
import com.itxinfei.finance.depository.entity.DepositoryRecord;
import com.itxinfei.finance.depository.mapper.DepositoryNotifyLogMapper;
import com.itxinfei.finance.depository.mapper.DepositoryRecordMapper;
import lombok.extern.slf4j.Slf4j;

import com.alibaba.fastjson2.JSON;

import com.alibaba.fastjson2.TypeReference;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import org.springframework.beans.BeanUtils;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;



import java.time.LocalDateTime;



@Slf4j
@Service

public class DepositoryRecordServiceImpl extends ServiceImpl<DepositoryRecordMapper, DepositoryRecord> implements DepositoryRecordService{



    @Autowired

    private ConfigService configService;



    @Autowired

    private OkHttpService okHttpService;



    @Autowired
    private Cache cache;

    @Autowired
    private DepositoryNotifyLogMapper depositoryNotifyLogMapper;



    @Override

    public GatewayRequest createConsumer(ConsumerRequest consumerRequest) {



        //1.保存交易记录

        saveDepositoryRecord(consumerRequest);



        //2.签名数据并返回

        String reqData=JSON.toJSONString(consumerRequest);

        String sign=RSAUtil.sign(reqData,configService.getP2pPrivateKey(),"utf-8");

        GatewayRequest gatewayRequest=new GatewayRequest();

        gatewayRequest.setServiceName("PERSONAL_REGISTER");

        gatewayRequest.setPlatformNo(configService.getP2pCode());

        gatewayRequest.setReqData(EncryptUtil.encodeURL(EncryptUtil

                .encodeUTF8StringBase64(reqData)));

        gatewayRequest.setSignature(EncryptUtil.encodeURL(sign));

        gatewayRequest.setDepositoryUrl(configService.getDepositoryUrl() + "/gateway");

        return gatewayRequest;



    }



    @Override

    public Boolean modifyRequestStatus(String requestNo, Integer requestsStatus) {
        // I-12：旧 REQUEST_STATUS 与 FR-134 STATUS 同写，避免两套状态口径
        String status = StatusCode.STATUS_IN.getCode() == requestsStatus ? "SUCCESS" : "FAIL";
        return update(Wrappers.<DepositoryRecord>lambdaUpdate()
                .eq(DepositoryRecord::getRequestNo, requestNo)
                .set(DepositoryRecord::getRequestStatus, requestsStatus)
                .set(DepositoryRecord::getStatus, status)
                .set(DepositoryRecord::getConfirmDate, LocalDateTime.now()));
    }

    /**
     * 存管异步通知留痕（I-12）。
     * 留痕失败只告警不抛：回调重试由存管侧语义保证，不能被本地落库异常放大成重复回调压力。
     */
    @Override
    public void saveNotifyLog(String requestNo, String serviceName, String platformNo, String reqPayload) {
        try {
            DepositoryNotifyLog notifyLog = new DepositoryNotifyLog();
            notifyLog.setRequestNo(requestNo);
            notifyLog.setServiceName(serviceName);
            notifyLog.setPlatformNo(platformNo);
            notifyLog.setDirection("IN");
            notifyLog.setReqPayload(reqPayload);
            notifyLog.setNotifyDate(LocalDateTime.now());
            notifyLog.setDeleted(false);
            depositoryNotifyLogMapper.insert(notifyLog);
        } catch (Exception e) {
            log.error("存管通知留痕失败 requestNo={}", requestNo, e);
        }
    }



    @Override

    public DepositoryResponseDTO<DepositoryBaseResponse> createProject(ProjectDTO projectDTO) {

        DepositoryRecord depositoryRecord = new DepositoryRecord(

                projectDTO.getRequestNo(),

                DepositoryRequestTypeCode.CREATE.getCode(),

                "Project",

                projectDTO.getId());



        // 1. 幂等性实现

        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);

        if (responseDTO != null) {

            return responseDTO;

        }

        // 根据requestNo获取交易记录

        depositoryRecord = getEntityByRequestNo(projectDTO.getRequestNo());



        //2. 签名数据

        // ProjectDTO 转换为 ProjectRequestDataDTO

        ProjectRequestDataDTO projectRequestDataDTO =

                convertProjectDTOToProjectRequestDataDTO(projectDTO,

                        depositoryRecord.getRequestNo());

        //转换为JSON

        String jsonString=JSON.toJSONString(projectRequestDataDTO);

        //base64

        String reqData=EncryptUtil.encodeUTF8StringBase64(jsonString);



        //3. 往银行存管系统发送数据(标的信息),根据结果修改状态并返回结果

        // url地址   发送哪些数据

        String url=configService.getDepositoryUrl()+"/service";

        // 怎么发  OKHttpClient   发送Http请求

        return sendHttpGet("CREATE_PROJECT",url,reqData,depositoryRecord);



      }



    @Override

    public DepositoryResponseDTO<DepositoryBaseResponse> userAutoPreTransaction(UserAutoPreTransactionRequest userAutoPreTransactionRequest) {

        //1. 保存交易记录（实现幂等性）

        DepositoryRecord depositoryRecord=new DepositoryRecord(userAutoPreTransactionRequest.getRequestNo(),userAutoPreTransactionRequest.getBizType(),"UserAutoPreTransactionRequest",userAutoPreTransactionRequest.getId());

        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO=handleIdempotent(depositoryRecord);

        if(responseDTO!=null){

            return responseDTO;

        }

        depositoryRecord = getEntityByRequestNo(userAutoPreTransactionRequest.getRequestNo());



        //2. 签名

        String jsonString=JSON.toJSONString(userAutoPreTransactionRequest);

        String reqData=EncryptUtil.encodeUTF8StringBase64(jsonString);



        //3. 发送数据到银行存管系统

        String url = configService.getDepositoryUrl() + "/service";

        return sendHttpGet("USER_AUTO_PRE_TRANSACTION", url, reqData,

                depositoryRecord);

    }



    @Override

    public DepositoryResponseDTO<DepositoryBaseResponse> confirmLoan(LoanRequest loanRequest) {

        DepositoryRecord depositoryRecord=new DepositoryRecord(loanRequest.getRequestNo(),DepositoryRequestTypeCode.FULL_LOAN.getCode(),"LoanRequest",loanRequest.getId());

        //幂等性实现

        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO=handleIdempotent(depositoryRecord);

        if(responseDTO!=null){

            return responseDTO;

        }



        depositoryRecord=getEntityByRequestNo(loanRequest.getRequestNo());



        //准备签名

        String jsonString=JSON.toJSONString(loanRequest);

        String reqData=EncryptUtil.encodeUTF8StringBase64(jsonString);



        //发送数据到银行存管系统

        String url = configService.getDepositoryUrl() + "/service";

        return sendHttpGet("CONFIRM_LOAN",url,reqData,depositoryRecord);

    }



    @Override

    public DepositoryResponseDTO<DepositoryBaseResponse> modifyProjectStatus(ModifyProjectStatusDTO modifyProjectStatusDTO) {

        DepositoryRecord depositoryRecord=new DepositoryRecord(modifyProjectStatusDTO.getRequestNo(),DepositoryRequestTypeCode.MODIFY_STATUS.getCode(),"Project",modifyProjectStatusDTO.getId());



        //幂等性实现

        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO=handleIdempotent(depositoryRecord);



        if(responseDTO!=null){

          return responseDTO;

        }



        depositoryRecord=getEntityByRequestNo(modifyProjectStatusDTO.getRequestNo());



        //准备签名

        String jsonString=JSON.toJSONString(modifyProjectStatusDTO);

        String reqData=EncryptUtil.encodeUTF8StringBase64(jsonString);



        //发送数据到银行存管系统

        String url = configService.getDepositoryUrl() + "/service";

        return sendHttpGet("MODIFY_PROJECT",url,reqData,depositoryRecord);

    }



    @Override

    public DepositoryResponseDTO<DepositoryBaseResponse> confirmRepayment(RepaymentRequest repaymentRequest) {

        //1.构造交易记录

        DepositoryRecord depositoryRecord = new DepositoryRecord(repaymentRequest.getRequestNo(), PreprocessBusinessTypeCode.REPAYMENT.getCode(),"Repayment",repaymentRequest.getId());



        //2.分布式事务幂等性实现

        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO =

                handleIdempotent(depositoryRecord);

        if (responseDTO != null) {

            return responseDTO;

        }



        //3.获取最新交易记录

        depositoryRecord=getEntityByRequestNo(repaymentRequest.getRequestNo());



        //4.请求银行存管系统进行还款

        final String jsonString = JSON.toJSONString(repaymentRequest);

        // 业务数据报文, base64处理，方便传输

        String reqData = EncryptUtil.encodeUTF8StringBase64(jsonString);

        // 拼接银行存管系统请求地址

        String url = configService.getDepositoryUrl() + "/service";

        // 封装通用方法, 请求银行存管系统

        return sendHttpGet("CONFIRM_REPAYMENT", url, reqData, depositoryRecord);



    }





    private DepositoryResponseDTO<DepositoryBaseResponse> sendHttpGet(

            String serviceName, String url, String reqData,

            DepositoryRecord depositoryRecord){

        // 银行存管系统接收的4大参数: serviceName, platformNo, reqData, signature

        // signature会在okHttp拦截器(SignatureInterceptor)中处理

        // 平台编号

        String platformNo = configService.getP2pCode();

        // redData签名

        // 发送请求, 获取结果, 如果检验签名失败, 拦截器会在结果中放入: "signature", "false"

        String responseBody = okHttpService

                .doSyncGet(url + "?serviceName=" + serviceName + "&platformNo=" +

                        platformNo + "&reqData=" + reqData);

        DepositoryResponseDTO<DepositoryBaseResponse> depositoryResponse = JSON

                .parseObject(responseBody,

                        new TypeReference<DepositoryResponseDTO<DepositoryBaseResponse>>(){});



        //封装返回的处理结果

        depositoryRecord.setResponseData(responseBody);



        // 响应后, 根据结果更新数据库( 进行签名判断 )

        // 判断签名(signature)是为 false, 如果是说明验签失败!

        if (!"false".equals(depositoryResponse.getSignature())) {

            // 成功 - 设置数据同步状态

            depositoryRecord.setRequestStatus(StatusCode.STATUS_IN.getCode());

            // 设置消息确认时间

            depositoryRecord.setConfirmDate(LocalDateTime.now());

            // 更新数据库

            updateById(depositoryRecord);

        } else {

            // 失败 - 设置数据同步状态

            depositoryRecord.setRequestStatus(StatusCode.STATUS_FAIL.getCode());

            // 设置消息确认时间

            depositoryRecord.setConfirmDate(LocalDateTime.now());

            // 更新数据库

            updateById(depositoryRecord);

            // 抛业务异常

            throw new BusinessException(DepositoryErrorCode.E_160101);

        }

        return depositoryResponse;

    }



    private ProjectRequestDataDTO convertProjectDTOToProjectRequestDataDTO(

            ProjectDTO projectDTO, String requestNo) {

        if(projectDTO==null){

            return null;

        }

        ProjectRequestDataDTO requestDataDTO = new ProjectRequestDataDTO();

        BeanUtils.copyProperties(projectDTO,requestDataDTO);

        requestDataDTO.setRequestNo(requestNo);

        return requestDataDTO;

    }

    /**

     * 保存交易记录

    */

    private DepositoryRecord saveDepositoryRecord(String requestNo,

                                                  String requestType,

                                                  String objectType,

                                                  Long objectId) {

        DepositoryRecord depositoryRecord = new DepositoryRecord();

        // 设置请求流水号

        depositoryRecord.setRequestNo(requestNo);

        // 设置请求类型

        depositoryRecord.setRequestType(requestType);

        // 设置关联业务实体类型

        depositoryRecord.setObjectType(objectType);

        // 设置关联业务实体标识

        depositoryRecord.setObjectId(objectId);

        // 设置请求时间

        depositoryRecord.setCreateDate(LocalDateTime.now());

        // 设置数据同步状态

        depositoryRecord.setRequestStatus(StatusCode.STATUS_OUT.getCode());

        // 保存数据

        save(depositoryRecord);

        return depositoryRecord;

    }



    /**

     * 保存交易记录

     */

    private DepositoryRecord saveDepositoryRecord(DepositoryRecord depositoryRecord) {



        // 设置请求时间

        depositoryRecord.setCreateDate(LocalDateTime.now());

        // 设置数据同步状态

        depositoryRecord.setRequestStatus(StatusCode.STATUS_OUT.getCode());

        // 保存数据

        save(depositoryRecord);

        return depositoryRecord;

    }



    private void saveDepositoryRecord(ConsumerRequest consumerRequest){

        DepositoryRecord depositoryRecord=new DepositoryRecord();

        depositoryRecord.setRequestNo(consumerRequest.getRequestNo());

        depositoryRecord.setRequestType(DepositoryRequestTypeCode.CONSUMER_CREATE.getCode());

        depositoryRecord.setObjectType("Consumer");

        depositoryRecord.setObjectId(consumerRequest.getId());

        depositoryRecord.setCreateDate(LocalDateTime.now());

        depositoryRecord.setRequestStatus(StatusCode.STATUS_OUT.getCode());

        save(depositoryRecord);

    }



    /**

     * 实现幂等性

     * @param depositoryRecord

     * @return

     */

    private DepositoryResponseDTO<DepositoryBaseResponse> handleIdempotent(DepositoryRecord depositoryRecord) {

        // 根据requestNo进行查询

        String requestNo=depositoryRecord.getRequestNo();

        DepositoryRecordDTO depositoryRecordDTO=getByRequestNo(requestNo);



        //1. 交易记录不存在,保存交易记录

        if(null==depositoryRecordDTO){

            saveDepositoryRecord(depositoryRecord);

            return null;

        }



        //2. 重复点击，重复请求，利用redis的原子性，争夺执行权

        if (StatusCode.STATUS_OUT.getCode() ==

                depositoryRecordDTO.getRequestStatus()) {

            //如果requestNo不存在则返回1,如果已经存在,则会返回（requestNo已存在个数+1）

            Long count = cache.incrBy(requestNo, 1L);

            if (count == 1) {

                cache.expire(requestNo, 10); //设置requestNo有效期5秒

                return null;

            }

            // 若count大于1，说明已有线程在执行该操作，直接返回“正在处理”

            if (count > 1) {

                throw new BusinessException(DepositoryErrorCode.E_160103);

            }

        }



        //3. 交易记录已经存在，并且状态是“已同步”

        return JSON.parseObject(depositoryRecordDTO.getResponseData(),

                new TypeReference<DepositoryResponseDTO<DepositoryBaseResponse>>(){

                });

    }



    private DepositoryRecordDTO getByRequestNo(String requestNo) {

        DepositoryRecord depositoryRecord = getEntityByRequestNo(requestNo);

        if (depositoryRecord == null) {

            return null;

        }

        DepositoryRecordDTO depositoryRecordDTO = new DepositoryRecordDTO();

        BeanUtils.copyProperties(depositoryRecord, depositoryRecordDTO);

        return depositoryRecordDTO;

    }



    private DepositoryRecord getEntityByRequestNo(String requestNo) {

        return getOne(new QueryWrapper<DepositoryRecord>().lambda()

                .eq(DepositoryRecord::getRequestNo, requestNo));

    }



}

