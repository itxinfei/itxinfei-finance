package com.itxinfei.finance.account.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.account.client.BankCardQueryClient;
import com.itxinfei.finance.account.client.ConsumerProfileClient;
import com.itxinfei.finance.account.client.DepositoryClient;
import com.itxinfei.finance.account.common.AccountErrorCode;
import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import com.itxinfei.finance.api.account.model.FundRecordDTO;
import com.itxinfei.finance.api.account.model.RechargeCmdDTO;
import com.itxinfei.finance.api.account.model.WithdrawCmdDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * FR-107/108 充值提现：校验、限额、存管结果落库与流水。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("充值/提现：校验、限额与状态落库")
class FundServiceTest {

    private static final String MOBILE = "13800138000";
    private static final String USER_NO = "U001";
    private static final String CARD_NUMBER = "4111111111111111";

    @Mock
    private AccountMapper accountMapper;
    @Mock
    private RechargeRecordMapper rechargeRecordMapper;
    @Mock
    private WithdrawRecordMapper withdrawRecordMapper;
    @Mock
    private PayPasswordService payPasswordService;
    @Mock
    private ConsumerProfileClient consumerProfileClient;
    @Mock
    private BankCardQueryClient bankCardQueryClient;
    @Mock
    private DepositoryClient depositoryClient;
    @Mock
    private AccountFlowService accountFlowService;
    @Mock
    private SmsService smsService;

    private FundService fundService;

    @BeforeEach
    void setUp() {
        fundService = new FundServiceImpl();
        ReflectionTestUtils.setField(fundService, "accountMapper", accountMapper);
        ReflectionTestUtils.setField(fundService, "rechargeRecordMapper", rechargeRecordMapper);
        ReflectionTestUtils.setField(fundService, "withdrawRecordMapper", withdrawRecordMapper);
        ReflectionTestUtils.setField(fundService, "payPasswordService", payPasswordService);
        ReflectionTestUtils.setField(fundService, "consumerProfileClient", consumerProfileClient);
        ReflectionTestUtils.setField(fundService, "bankCardQueryClient", bankCardQueryClient);
        ReflectionTestUtils.setField(fundService, "depositoryClient", depositoryClient);
        ReflectionTestUtils.setField(fundService, "accountFlowService", accountFlowService);
        ReflectionTestUtils.setField(fundService, "smsService", smsService);
        ReflectionTestUtils.setField(fundService, "rechargeMaxAmount", new BigDecimal("50000"));
        ReflectionTestUtils.setField(fundService, "withdrawMaxAmountPerOrder", new BigDecimal("50000"));
        ReflectionTestUtils.setField(fundService, "withdrawMaxAmountPerDay", new BigDecimal("200000"));
        ReflectionTestUtils.setField(fundService, "withdrawFeeRate", BigDecimal.ZERO);
    }

    private void mockAccountAndProfile() {
        Account account = new Account();
        account.setId(1L);
        account.setMobile(MOBILE);
        when(accountMapper.selectOne(any())).thenReturn(account);

        ConsumerDTO profile = new ConsumerDTO();
        profile.setId(10L);
        profile.setUserNo(USER_NO);
        profile.setStatus(1);
        when(consumerProfileClient.getByMobile(MOBILE)).thenReturn(profile);

        BankCardDTO card = new BankCardDTO();
        card.setBankCode("ICBC");
        card.setBankName("工商银行");
        card.setCardNumber(CARD_NUMBER);
        card.setMobile(MOBILE);
        card.setStatus(1);
        when(bankCardQueryClient.listByConsumerId(10L)).thenReturn(List.of(card));
    }

    private RechargeCmdDTO rechargeCmd(String amount) {
        RechargeCmdDTO cmd = new RechargeCmdDTO();
        cmd.setCardNumber(CARD_NUMBER);
        cmd.setAmount(new BigDecimal(amount));
        cmd.setPayPassword("123456");
        return cmd;
    }

    private WithdrawCmdDTO withdrawCmd(String amount) {
        WithdrawCmdDTO cmd = new WithdrawCmdDTO();
        cmd.setCardNumber(CARD_NUMBER);
        cmd.setAmount(new BigDecimal(amount));
        cmd.setPayPassword("123456");
        cmd.setSmsKey("key");
        cmd.setSmsCode("123456");
        return cmd;
    }

    private BusinessException expectError(Runnable action) {
        return org.junit.jupiter.api.Assertions.assertThrows(BusinessException.class, action::run);
    }

    @Test
    @DisplayName("充值成功：记录成功并写收入流水")
    void shouldRechargeSuccess() {
        mockAccountAndProfile();
        when(depositoryClient.recharge(eq(USER_NO), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(DepositoryClient.Result.success());

        FundRecordDTO result = fundService.recharge(MOBILE, rechargeCmd("1000"));

        assertEquals(FundConstants.STATUS_SUCCESS, result.getStatus());
        assertNotNull(result.getRequestNo());
        ArgumentCaptor<RechargeRecord> captor = ArgumentCaptor.forClass(RechargeRecord.class);
        verify(rechargeRecordMapper).updateById(captor.capture());
        assertEquals(FundConstants.STATUS_SUCCESS, captor.getValue().getCallbackStatus());
        verify(accountFlowService).saveFlow(eq(1L), eq(FundConstants.BIZ_TYPE_RECHARGE),
                eq(new BigDecimal("1000")), eq(FundConstants.DIRECTION_IN), any(), anyString(), anyString());
    }

    @Test
    @DisplayName("存管拒绝：记录失败原因")
    void shouldMarkFailWhenDepositoryRejects() {
        mockAccountAndProfile();
        when(depositoryClient.recharge(eq(USER_NO), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(DepositoryClient.Result.fail("余额不足"));

        FundRecordDTO result = fundService.recharge(MOBILE, rechargeCmd("1000"));

        assertEquals(FundConstants.STATUS_FAIL, result.getStatus());
        assertEquals("余额不足", result.getRemark());
        verify(accountFlowService, never()).saveFlow(anyLong(), anyString(), any(), any(), any(), anyString(), anyString());
    }

    @Test
    @DisplayName("卡不属于当前用户被拒绝")
    void shouldRejectForeignCard() {
        mockAccountAndProfile();
        when(bankCardQueryClient.listByConsumerId(10L)).thenReturn(Collections.emptyList());

        BusinessException e = expectError(() -> fundService.recharge(MOBILE, rechargeCmd("1000")));

        assertEquals(AccountErrorCode.E_130702, e.getErrorCode());
        verify(depositoryClient, never()).recharge(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("金额超单笔限额被拒绝")
    void shouldRejectOverLimit() {
        mockAccountAndProfile();

        BusinessException e = expectError(() -> fundService.recharge(MOBILE, rechargeCmd("60000")));

        assertEquals(AccountErrorCode.E_130704, e.getErrorCode());
        verify(depositoryClient, never()).recharge(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("用户资料缺失被拒绝")
    void shouldRejectWithoutProfile() {
        Account account = new Account();
        account.setId(1L);
        account.setMobile(MOBILE);
        when(accountMapper.selectOne(any())).thenReturn(account);
        when(consumerProfileClient.getByMobile(MOBILE)).thenReturn(null);

        BusinessException e = expectError(() -> fundService.recharge(MOBILE, rechargeCmd("1000")));

        assertEquals(AccountErrorCode.E_130701, e.getErrorCode());
    }

    @Test
    @DisplayName("提现成功：记录成功并写支出流水")
    void shouldWithdrawSuccess() {
        mockAccountAndProfile();
        DepositoryClient.Balance balance = new DepositoryClient.Balance();
        balance.setBalance(new BigDecimal("9000"));
        when(depositoryClient.queryBalance(USER_NO)).thenReturn(balance);
        when(withdrawRecordMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(depositoryClient.withdraw(eq(USER_NO), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(DepositoryClient.Result.success());

        FundRecordDTO result = fundService.withdraw(MOBILE, withdrawCmd("1000"));

        assertEquals(FundConstants.STATUS_SUCCESS, result.getStatus());
        ArgumentCaptor<WithdrawRecord> captor = ArgumentCaptor.forClass(WithdrawRecord.class);
        verify(withdrawRecordMapper).updateById(captor.capture());
        assertEquals(FundConstants.STATUS_SUCCESS, captor.getValue().getCallbackStatus());
        verify(accountFlowService).saveFlow(eq(1L), eq(FundConstants.BIZ_TYPE_WITHDRAW),
                eq(new BigDecimal("1000")), eq(FundConstants.DIRECTION_OUT), any(), anyString(), anyString());
    }

    @Test
    @DisplayName("余额不足被拒绝（查询失败同样拒绝）")
    void shouldRejectWhenBalanceNotEnough() {
        mockAccountAndProfile();
        when(depositoryClient.queryBalance(USER_NO)).thenReturn(null);

        BusinessException e = expectError(() -> fundService.withdraw(MOBILE, withdrawCmd("1000")));

        assertEquals(AccountErrorCode.E_130705, e.getErrorCode());
        verify(depositoryClient, never()).withdraw(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("超出单日累计限额被拒绝")
    void shouldRejectOverDailyLimit() {
        mockAccountAndProfile();
        DepositoryClient.Balance balance = new DepositoryClient.Balance();
        balance.setBalance(new BigDecimal("900000"));
        when(depositoryClient.queryBalance(USER_NO)).thenReturn(balance);

        WithdrawRecord today = new WithdrawRecord();
        today.setAmount(new BigDecimal("199000"));
        today.setCreateDate(LocalDateTime.now());
        when(withdrawRecordMapper.selectList(any())).thenReturn(List.of(today));

        BusinessException e = expectError(() -> fundService.withdraw(MOBILE, withdrawCmd("5000")));

        assertEquals(AccountErrorCode.E_130706, e.getErrorCode());
        verify(depositoryClient, never()).withdraw(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("支付密码错误按 FR-105 异常透传")
    void shouldPropagatePayPasswordError() {
        mockAccountAndProfile();
        org.mockito.Mockito.doThrow(new BusinessException(AccountErrorCode.E_130603))
                .when(payPasswordService).verify(MOBILE, "123456");

        BusinessException e = expectError(() -> fundService.withdraw(MOBILE, withdrawCmd("1000")));

        assertEquals(AccountErrorCode.E_130603, e.getErrorCode());
        verify(depositoryClient, never()).withdraw(any(), any(), any(), any(), any(), any(), any(), any());
    }
}
