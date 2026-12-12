package com.itxinfei.finance.account.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * FR-107/108 异步通知：按请求流水号幂等更新本地记录与流水（AC2/AC3）。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("存管异步通知：幂等落库与流水补偿")
class FundNotifyServiceTest {

    private static final String REQUEST_NO = "REQ20261129001";
    private static final BigDecimal AMOUNT = new BigDecimal("100.00");
    private static final BigDecimal BALANCE = new BigDecimal("900.00");

    @Mock
    private RechargeRecordMapper rechargeRecordMapper;
    @Mock
    private WithdrawRecordMapper withdrawRecordMapper;
    @Mock
    private AccountFlowService accountFlowService;

    private FundNotifyServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FundNotifyServiceImpl();
        ReflectionTestUtils.setField(service, "rechargeRecordMapper", rechargeRecordMapper);
        ReflectionTestUtils.setField(service, "withdrawRecordMapper", withdrawRecordMapper);
        ReflectionTestUtils.setField(service, "accountFlowService", accountFlowService);
    }

    private RechargeRecord pendingRecharge() {
        return new RechargeRecord().setRequestNo(REQUEST_NO).setAccountId(1L)
                .setAmount(AMOUNT).setCallbackStatus(FundConstants.STATUS_PENDING);
    }

    private WithdrawRecord pendingWithdraw() {
        return new WithdrawRecord().setRequestNo(REQUEST_NO).setAccountId(1L)
                .setAmount(AMOUNT).setCallbackStatus(FundConstants.STATUS_PENDING);
    }

    @Test
    @DisplayName("充值成功通知：记录置成功并补入账流水")
    void shouldApplySuccessOnRechargeNotify() {
        RechargeRecord record = pendingRecharge();
        when(rechargeRecordMapper.selectOne(any())).thenReturn(record);

        service.handle(FundConstants.BIZ_TYPE_RECHARGE,
                "{\"requestNo\":\"" + REQUEST_NO + "\",\"status\":1,\"balance\":900.00}");

        assertEquals(FundConstants.STATUS_SUCCESS, record.getCallbackStatus());
        assertNull(record.getRemark());
        verify(rechargeRecordMapper).updateById(any(RechargeRecord.class));
        verify(accountFlowService).saveFlow(eq(1L), eq(FundConstants.BIZ_TYPE_RECHARGE), eq(AMOUNT),
                eq(FundConstants.DIRECTION_IN), eq(BALANCE), eq(REQUEST_NO), any());
    }

    @Test
    @DisplayName("提现失败通知：记录置失败带原因，不写流水")
    void shouldMarkFailWithoutFlow() {
        WithdrawRecord record = pendingWithdraw();
        when(withdrawRecordMapper.selectOne(any())).thenReturn(record);

        service.handle(FundConstants.BIZ_TYPE_WITHDRAW,
                "{\"requestNo\":\"" + REQUEST_NO + "\",\"status\":2,\"respMsg\":\"余额不足\"}");

        assertEquals(FundConstants.STATUS_FAIL, record.getCallbackStatus());
        assertEquals("余额不足", record.getRemark());
        verify(withdrawRecordMapper).updateById(any(WithdrawRecord.class));
        verify(accountFlowService, never()).saveFlow(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("重复通知幂等：已成功记录直接忽略")
    void shouldIgnoreDuplicateNotify() {
        RechargeRecord record = pendingRecharge();
        record.setCallbackStatus(FundConstants.STATUS_SUCCESS);
        when(rechargeRecordMapper.selectOne(any())).thenReturn(record);

        service.handle(FundConstants.BIZ_TYPE_RECHARGE,
                "{\"requestNo\":\"" + REQUEST_NO + "\",\"status\":1,\"balance\":900}");

        verify(rechargeRecordMapper, never()).updateById(any(RechargeRecord.class));
        verify(accountFlowService, never()).saveFlow(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("未知请求流水号：忽略且不写流水")
    void shouldIgnoreUnknownRequestNo() {
        when(rechargeRecordMapper.selectOne(any())).thenReturn(null);

        service.handle(FundConstants.BIZ_TYPE_RECHARGE,
                "{\"requestNo\":\"NOT_EXIST\",\"status\":1}");

        verify(accountFlowService, never()).saveFlow(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("待处理状态：交给补偿扫描，不落终态")
    void shouldIgnorePendingStatus() {
        RechargeRecord record = pendingRecharge();

        service.handle(FundConstants.BIZ_TYPE_RECHARGE,
                "{\"requestNo\":\"" + REQUEST_NO + "\",\"status\":0}");

        assertEquals(FundConstants.STATUS_PENDING, record.getCallbackStatus());
        verify(rechargeRecordMapper, never()).updateById(any(RechargeRecord.class));
        verify(accountFlowService, never()).saveFlow(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("兼容 transactionStatus=SUCCESS 报文")
    void shouldParseTransactionStatusSuccess() {
        RechargeRecord record = pendingRecharge();
        when(rechargeRecordMapper.selectOne(any())).thenReturn(record);

        service.handle(FundConstants.BIZ_TYPE_RECHARGE,
                "{\"requestNo\":\"" + REQUEST_NO + "\",\"transactionStatus\":\"SUCCESS\"}");

        assertEquals(FundConstants.STATUS_SUCCESS, record.getCallbackStatus());
    }

    @Test
    @DisplayName("空报文与缺流水号：不抛异常")
    void shouldSkipMalformedMessage() {
        service.handle(FundConstants.BIZ_TYPE_RECHARGE, "");
        service.handle(FundConstants.BIZ_TYPE_RECHARGE, "{\"status\":1}");
        service.handle(FundConstants.BIZ_TYPE_WITHDRAW, "not-json");

        verify(rechargeRecordMapper, never()).updateById(any(RechargeRecord.class));
        verify(withdrawRecordMapper, never()).updateById(any(WithdrawRecord.class));
        verify(accountFlowService, never()).saveFlow(any(), any(), any(), any(), any(), any(), any());
    }
}
