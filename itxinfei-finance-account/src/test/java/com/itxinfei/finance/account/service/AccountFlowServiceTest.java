package com.itxinfei.finance.account.service;

import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.entity.AccountFlow;
import com.itxinfei.finance.account.mapper.AccountFlowMapper;
import com.itxinfei.finance.account.mapper.AccountMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 账户账变流水（FR-106 / I-09）。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("账户账变流水")
class AccountFlowServiceTest {

    @Mock
    private AccountFlowMapper accountFlowMapper;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountFlowServiceImpl service;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("AC2 业务流水号重复 → 幂等跳过，不重复写库")
    void saveFlow_should_skip_when_biz_no_exists() {
        when(accountFlowMapper.selectCount(any())).thenReturn(1L);

        service.saveFlow(1L, "RECHARGE", new BigDecimal("100"), 1, new BigDecimal("100"),
                "BIZ-1", "充值");

        verify(accountFlowMapper, never()).insert(any(com.itxinfei.finance.account.entity.AccountFlow.class));
    }

    @Test
    @DisplayName("任意资金操作生成账变流水并带余额快照")
    void saveFlow_should_insert_when_new_biz_no() {
        when(accountFlowMapper.selectCount(any())).thenReturn(0L);

        service.saveFlow(1L, "TENDER", new BigDecimal("50"), -1, new BigDecimal("50"),
                "BIZ-2", "投标冻结");

        ArgumentCaptor<AccountFlow> captor = ArgumentCaptor.forClass(AccountFlow.class);
        verify(accountFlowMapper).insert(captor.capture());
        assertEquals("BIZ-2", captor.getValue().getBizNo());
        assertEquals(-1, captor.getValue().getDirection());
        assertNotNull(captor.getValue().getCreateDate());
    }

    @Test
    @DisplayName("缺业务流水号 → 拒绝写入且不查库")
    void saveFlow_should_reject_without_biz_no() {
        service.saveFlow(1L, "RECHARGE", BigDecimal.TEN, 1, BigDecimal.TEN, " ", null);

        verify(accountFlowMapper, never()).selectCount(any());
        verify(accountFlowMapper, never()).insert(any(com.itxinfei.finance.account.entity.AccountFlow.class));
    }

    @Test
    @DisplayName("资产总览按流水汇总收入/支出与最近快照")
    void getAsset_should_aggregate_flow_rows() {
        Map<String, Object> agg = new LinkedHashMap<>();
        agg.put("FLOW_COUNT", 3L);
        agg.put("TOTAL_INCOME", new BigDecimal("300"));
        agg.put("TOTAL_EXPENSE", new BigDecimal("80"));
        agg.put("BALANCE_AFTER", new BigDecimal("220"));
        when(accountFlowMapper.aggregateAsset(7L)).thenReturn(agg);

        var asset = service.getAsset(7L);

        assertEquals(3L, asset.getFlowCount());
        assertEquals(0, new BigDecimal("300").compareTo(asset.getTotalIncome()));
        assertEquals(0, new BigDecimal("80").compareTo(asset.getTotalExpense()));
        assertEquals(0, new BigDecimal("220").compareTo(asset.getBalanceAfter()));
    }

    @Test
    @DisplayName("JWT 取 mobile → 映射账户标识；无 JWT 时返回 null")
    void getMyAccount_should_use_jwt_mobile() {
        assertNull(service.getMyAccount());

        Jwt jwt = Jwt.withTokenValue("t").header("alg", "RS256")
                .claim("mobile", "13800000000").build();
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken(jwt, "read"));

        Account account = new Account();
        account.setId(42L);
        when(accountMapper.selectOne(any())).thenReturn(account);
        when(accountFlowMapper.aggregateAsset(42L)).thenReturn(new LinkedHashMap<>());

        assertNotNull(service.getMyAccount());
        verify(accountFlowMapper).aggregateAsset(42L);
    }
}
