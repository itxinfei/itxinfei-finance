package com.itxinfei.finance.account.scheduler;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.account.client.DepositoryClient;
import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.entity.RechargeRecord;
import com.itxinfei.finance.account.mapper.RechargeRecordMapper;
import com.itxinfei.finance.account.mapper.WithdrawRecordMapper;
import com.itxinfei.finance.account.service.FundNotifyService;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * FR-107/108 AC3：回调超时补偿扫描的转发与容错。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("资金补偿扫描：回查存管并走幂等更新")
class FundCompensateSchedulerTest {

    private static final String REQUEST_NO = "REQ20261129001";

    @Mock
    private RechargeRecordMapper rechargeRecordMapper;
    @Mock
    private WithdrawRecordMapper withdrawRecordMapper;
    @Mock
    private DepositoryClient depositoryClient;
    @Mock
    private FundNotifyService fundNotifyService;

    private FundCompensateScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new FundCompensateScheduler();
        ReflectionTestUtils.setField(scheduler, "rechargeRecordMapper", rechargeRecordMapper);
        ReflectionTestUtils.setField(scheduler, "withdrawRecordMapper", withdrawRecordMapper);
        ReflectionTestUtils.setField(scheduler, "depositoryClient", depositoryClient);
        ReflectionTestUtils.setField(scheduler, "fundNotifyService", fundNotifyService);
        ReflectionTestUtils.setField(scheduler, "timeoutMinutes", 5L);
        ReflectionTestUtils.setField(scheduler, "maxCount", 100);
    }

    private void pendingRecords(List<RechargeRecord> recharges) {
        when(rechargeRecordMapper.selectList(any())).thenReturn(recharges);
        when(withdrawRecordMapper.selectList(any())).thenReturn(Collections.emptyList());
    }

    private DepositoryClient.RecordResult result(Integer status, BigDecimal amount) {
        DepositoryClient.RecordResult r = new DepositoryClient.RecordResult();
        r.setStatus(status);
        r.setAmount(amount);
        return r;
    }

    @Test
    @DisplayName("存管已处理成功：按同一幂等口径落本地结果")
    void shouldApplySuccessWhenDepositoryFinished() {
        RechargeRecord record = new RechargeRecord().setRequestNo(REQUEST_NO);
        pendingRecords(Collections.singletonList(record));
        when(depositoryClient.queryRecord(eq(FundConstants.BIZ_TYPE_RECHARGE), eq(REQUEST_NO)))
                .thenReturn(result(1, new BigDecimal("100.00")));

        scheduler.compensate();

        verify(fundNotifyService).applyResult(FundConstants.BIZ_TYPE_RECHARGE, REQUEST_NO,
                FundConstants.STATUS_SUCCESS, null, new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("存管仍待处理或查询失败：不推终态")
    void shouldSkipPendingOrUnknown() {
        RechargeRecord record = new RechargeRecord().setRequestNo(REQUEST_NO);
        pendingRecords(Collections.singletonList(record));
        when(depositoryClient.queryRecord(any(), any())).thenReturn(result(0, BigDecimal.ZERO));

        scheduler.compensate();

        verify(fundNotifyService, never()).applyResult(any(), any(), any(Integer.class), any(), any());
    }

    @Test
    @DisplayName("单条查询异常：不中断整轮扫描")
    void shouldNotBreakOnQueryError() {
        RechargeRecord record = new RechargeRecord().setRequestNo(REQUEST_NO);
        pendingRecords(Collections.singletonList(record));
        when(depositoryClient.queryRecord(any(), any()))
                .thenThrow(new RuntimeException("network down"));

        assertDoesNotThrow(() -> scheduler.compensate());

        verify(withdrawRecordMapper).selectList(any());
        verify(fundNotifyService, never()).applyResult(any(), any(), any(Integer.class), any(), any());
    }
}
