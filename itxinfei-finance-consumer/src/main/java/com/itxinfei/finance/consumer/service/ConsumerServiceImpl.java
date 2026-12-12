package com.itxinfei.finance.consumer.service;

import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountRegisterDTO;
import com.itxinfei.finance.api.consumer.model.*;
import com.itxinfei.finance.api.depository.GatewayRequest;
import com.itxinfei.finance.api.depository.model.DepositoryConsumerResponse;
import com.itxinfei.finance.common.domain.*;
import com.itxinfei.finance.common.util.CodeNoUtil;
import com.itxinfei.finance.common.util.IDCardUtil;
import com.itxinfei.finance.consumer.agent.AccountApiAgent;
import com.itxinfei.finance.consumer.agent.DepositoryAgentApiAgent;
import com.itxinfei.finance.consumer.common.ConsumerErrorCode;
import com.itxinfei.finance.consumer.entity.BankCard;
import com.itxinfei.finance.consumer.entity.Consumer;
import com.itxinfei.finance.consumer.mapper.ConsumerMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.finance.consumer.depository.BalanceQueryClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements ConsumerService {

    @Autowired
    private AccountApiAgent accountApiAgent;

    @Autowired
    private BankCardService bankCardService;

    @Autowired
    private DepositoryAgentApiAgent depositoryAgentApiAgent;

    @Autowired
    private BalanceQueryClient balanceQueryClient;

    @Override
    public Integer checkMobile(String mobile) {
        return getByMobile(mobile)!=null?1:0;
    }

    @Override
    public ConsumerDTO getByMobile(String mobile){
        Consumer consumer=getOne(new QueryWrapper<Consumer>().lambda().eq(Consumer::getMobile,mobile));
        return convertConsumerEntityToDTO(consumer);
    }

    @Override
    public BorrowerDTO getBorrower(Long id) {
        ConsumerDTO consumerDTO=get(id);
        BorrowerDTO borrowerDTO=new BorrowerDTO();
        BeanUtils.copyProperties(consumerDTO,borrowerDTO);

        Map<String,String> cardInfo=IDCardUtil.getInfo(borrowerDTO.getIdNumber());
        borrowerDTO.setAge(new Integer(cardInfo.get("age")));
        borrowerDTO.setBirthday(cardInfo.get("birthday"));
        borrowerDTO.setGender(cardInfo.get("gender"));
        return borrowerDTO;
    }

    private ConsumerDTO get(Long id) {
        Consumer entity = getById(id);
        if (entity == null) {
            log.info("id为{}的用户信息不存在", id);
            throw new BusinessException(ConsumerErrorCode.E_140101);
        }
        return convertConsumerEntityToDTO(entity);
    }

    @Override
    @GlobalTransactional
    public void register(ConsumerRegisterDTO consumerRegisterDTO) {
        if(checkMobile(consumerRegisterDTO.getMobile())==1){
            throw new BusinessException(ConsumerErrorCode.E_140107);
        }
        Consumer consumer=new Consumer();
        BeanUtils.copyProperties(consumerRegisterDTO, consumer);
        consumer.setUsername(CodeNoUtil.getNo(CodePrefixCode.CODE_NO_PREFIX));
        consumerRegisterDTO.setUsername(consumer.getUsername());
        consumer.setUserNo(CodeNoUtil.getNo(CodePrefixCode.CODE_REQUEST_PREFIX));
        consumer.setIsBindCard(0);
        save(consumer);

        //远程调用account
        AccountRegisterDTO accountRegisterDTO=new AccountRegisterDTO();
        BeanUtils.copyProperties(consumerRegisterDTO, accountRegisterDTO);
        RestResponse<AccountDTO> restResponse=accountApiAgent.register(accountRegisterDTO);
        if(restResponse.getCode()!= CommonErrorCode.SUCCESS.getCode()){
            throw new BusinessException(ConsumerErrorCode.E_140106);
        }
    }

    /**
     * 开户绑卡（I-04）：本地写用户/银行卡 + 远程调存管创建用户，属资金操作，纳入全局事务。
     * 远程失败时本地更新一并回滚。
     */
    @Override
    @GlobalTransactional(rollbackFor = Exception.class)
    public RestResponse<GatewayRequest> createConsumer(ConsumerRequest consumerRequest) {
        //1.判断当前用户是否已经开户
        ConsumerDTO consumerDTO=getByMobile(consumerRequest.getMobile());
        if(consumerDTO.getIsBindCard()==1){
            throw new BusinessException(ConsumerErrorCode.E_140105);
        }

        //2.判断提交过来的银行卡是否已被绑定
       BankCardDTO bankCardDTO = bankCardService.getByCardNumber(consumerRequest.getCardNumber());
        if(bankCardDTO!=null && bankCardDTO.getStatus()== StatusCode.STATUS_IN.getCode()){
            throw  new BusinessException(ConsumerErrorCode.E_140151);
        }

        //3.更新用户的信息
        consumerRequest.setId(consumerDTO.getId());
        //产生请求流水号和用户编号
        consumerRequest.setUserNo(CodeNoUtil.getNo(CodePrefixCode.CODE_CONSUMER_PREFIX));
        consumerRequest.setRequestNo(CodeNoUtil.getNo(CodePrefixCode.CODE_REQUEST_PREFIX));
        //设置查询条件和需要更新的数据
        UpdateWrapper<Consumer> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(Consumer::getMobile,consumerDTO.getMobile());
        updateWrapper.lambda().set(Consumer::getUserNo, consumerRequest.getUserNo());
        updateWrapper.lambda().set(Consumer::getRequestNo, consumerRequest.getRequestNo());
        updateWrapper.lambda().set(Consumer::getFullname, consumerRequest.getFullname());
        updateWrapper.lambda().set(Consumer::getIdNumber, consumerRequest.getIdNumber());
        updateWrapper.lambda().set(Consumer::getAuthList, "ALL");
        update(updateWrapper);

        //4.保存银行卡信息
        BankCard bankCard=new BankCard();
        bankCard.setConsumerId(consumerDTO.getId());
        bankCard.setBankCode(consumerRequest.getBankCode());
        bankCard.setCardNumber(consumerRequest.getCardNumber());
        bankCard.setMobile(consumerRequest.getMobile());
        bankCard.setStatus(StatusCode.STATUS_OUT.getCode());
        BankCardDTO existBankCard = bankCardService.getByConsumerId(bankCard.getConsumerId());
        if (existBankCard != null) {
            bankCard.setId(existBankCard.getId());
        }
        bankCardService.saveOrUpdate(bankCard);

        //5.准备数据，发起远程调用，把数据发到存管代理服务
        return depositoryAgentApiAgent.createConsumer(consumerRequest);
    }

    @Override
    @Transactional
    public Boolean modifyResult(DepositoryConsumerResponse response) {
        Consumer consumer = getByRequestNo(response.getRequestNo());
        int status = DepositoryReturnCode.RETURN_CODE_00000.getCode()
                .equals(response.getRespCode()) ? StatusCode.STATUS_IN.getCode()
                :StatusCode.STATUS_FAIL.getCode();
        //更新开户结果
        update(Wrappers.<Consumer>lambdaUpdate().eq(Consumer::getId, consumer.getId())
                .set(Consumer::getIsBindCard, status).set(Consumer::getStatus, status));
        //更新银行卡信息
        return bankCardService.update(Wrappers.<BankCard>lambdaUpdate()
                .eq(BankCard::getConsumerId, consumer.getId())
                .set(BankCard::getStatus, status).set(BankCard::getBankCode, response.getBankCode())
                .set(BankCard::getBankName, response.getBankName()));
    }

    private Consumer getByRequestNo(String requestNo){
        return getOne(Wrappers.<Consumer>lambdaQuery().eq(Consumer::getRequestNo,requestNo));
    }

    /**
     * 确认注册（预留）。资金操作走 Seata AT 模式后，正常提交由全局事务统一完成，本方法无调用场景。
     */
    public void confirmRegister(ConsumerRegisterDTO consumerRegisterDTO) {
        log.info("execute confirmRegister");
    }

    /**
     * 注销注册（人工修复/非事务场景手动回滚用）。开启 AT 模式后异常回滚由 undo_log 自动完成，不再依赖此方法。
     */
    public void cancelRegister(ConsumerRegisterDTO consumerRegisterDTO) {
        log.info("execute cancelRegister");
        remove(Wrappers.<Consumer>lambdaQuery().eq(Consumer::getMobile,
                consumerRegisterDTO.getMobile()));
    }

    /** 分页查询每页条数上限 */
    private static final int MAX_PAGE_SIZE = 200;

    @Override
    public PageVO<ConsumerDTO> getConsumerPage(String mobile, String userNo,
                                               Integer status, Integer pageNo, Integer pageSize) {
        int page = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        QueryWrapper<Consumer> countWrapper = buildQueryWrapper(mobile, userNo, status);
        long total = baseMapper.selectCount(countWrapper);
        List<ConsumerDTO> records = Collections.emptyList();
        if (total > 0) {
            QueryWrapper<Consumer> listWrapper = buildQueryWrapper(mobile, userNo, status);
            listWrapper.last("LIMIT " + ((long) (page - 1) * size) + ", " + size);
            List<Consumer> list = baseMapper.selectList(listWrapper);
            records = list.stream().map(this::convertConsumerEntityToDTO).toList();
        }
        PageVO<ConsumerDTO> pageVO = new PageVO<>();
        pageVO.setContent(records);
        pageVO.setTotal(total);
        pageVO.setPageNo(page);
        pageVO.setPageSize(size);
        return pageVO;
    }

    /**
     * 构造列表/计数共用的查询条件
     * @param mobile  手机号（模糊）
     * @param userNo  用户编号（精确）
     * @param status  状态
     * @return 查询条件
     */
    private QueryWrapper<Consumer> buildQueryWrapper(String mobile, String userNo, Integer status) {
        QueryWrapper<Consumer> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .like(mobile != null && !mobile.isEmpty(), Consumer::getMobile, mobile)
                .eq(userNo != null && !userNo.isEmpty(), Consumer::getUserNo, userNo)
                .eq(status != null, Consumer::getStatus, status)
                .orderByDesc(Consumer::getId);
        return wrapper;
    }

    @Override
    public BalanceDetailsDTO getBalanceFromDepository(String userNo) {
        return balanceQueryClient.getBalance(userNo);
    }

    /**
        * entity转为dto
        * @param entity
        * @return
     **/
    private ConsumerDTO convertConsumerEntityToDTO(Consumer entity) {
        if (entity == null) {
            return null;
        }
        ConsumerDTO dto = new ConsumerDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

}
