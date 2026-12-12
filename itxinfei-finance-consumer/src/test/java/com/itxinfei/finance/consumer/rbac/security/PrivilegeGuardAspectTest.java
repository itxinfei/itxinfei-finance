package com.itxinfei.finance.consumer.rbac.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.agent.AccountApiAgent;
import com.itxinfei.finance.consumer.rbac.service.RbacService;
import java.lang.reflect.Method;
import java.util.Collections;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * RBAC 闭环：账号解析器与权限校验切面（fail closed 口径）。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RBAC 权限校验：账号解析 + 切面拦截")
class PrivilegeGuardAspectTest {

    private static final String MOBILE = "13800138000";

    @Mock
    private AccountApiAgent accountApiAgent;

    @Mock
    private RbacService rbacService;

    @Mock
    private ProceedingJoinPoint joinPoint;

    private AccountResolver accountResolver;
    private PrivilegeGuardAspect aspect;

    /** 用于反射取得注解实例的载体方法 */
    @RequirePrivilege("consumer:user:list")
    void annotatedMethod() {
        // no-op
    }

    @BeforeEach
    void setUp() throws Exception {
        accountResolver = new AccountResolver(accountApiAgent);
        aspect = new PrivilegeGuardAspect(rbacService, accountResolver);
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(MOBILE)
                .claim("mobile", MOBILE)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(jwt, null, Collections.emptyList()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private RequirePrivilege annotation() throws NoSuchMethodException {
        Method method = getClass().getDeclaredMethod("annotatedMethod");
        return method.getAnnotation(RequirePrivilege.class);
    }

    @Test
    @DisplayName("有权限：放行并透传方法返回值")
    void shouldProceedWhenAllowed() throws Throwable {
        when(accountApiAgent.getAccountIdByMobile(MOBILE)).thenReturn(RestResponse.success(1L));
        when(rbacService.hasAuthority(1L, "consumer:user:list")).thenReturn(true);
        when(joinPoint.proceed()).thenReturn("ok");

        Object result = aspect.check(joinPoint, annotation());

        assertEquals("ok", result);
        verify(joinPoint, times(1)).proceed();
    }

    @Test
    @DisplayName("无权限：抛 140501，不执行目标方法")
    void shouldRejectWithoutProceeding() throws Throwable {
        when(accountApiAgent.getAccountIdByMobile(MOBILE)).thenReturn(RestResponse.success(1L));
        when(rbacService.hasAuthority(1L, "consumer:user:list")).thenReturn(false);

        assertThrows(BusinessException.class, () -> aspect.check(joinPoint, annotation()));
        verify(joinPoint, never()).proceed();
    }

    @Test
    @DisplayName("账号解析失败：fail closed 拒绝")
    void shouldRejectWhenAccountMissing() throws Throwable {
        when(accountApiAgent.getAccountIdByMobile(MOBILE))
                .thenThrow(new IllegalStateException("account down"));

        assertThrows(BusinessException.class, () -> aspect.check(joinPoint, annotation()));
        verify(joinPoint, never()).proceed();
        verify(rbacService, never()).hasAuthority(any(), any());
    }

    @Test
    @DisplayName("权限查询异常：fail closed 拒绝")
    void shouldRejectWhenRbacQueryFails() throws Throwable {
        when(accountApiAgent.getAccountIdByMobile(MOBILE)).thenReturn(RestResponse.success(1L));
        when(rbacService.hasAuthority(1L, "consumer:user:list"))
                .thenThrow(new IllegalStateException("db down"));

        assertThrows(BusinessException.class, () -> aspect.check(joinPoint, annotation()));
        verify(joinPoint, never()).proceed();
    }

    @Test
    @DisplayName("账号解析结果按 TTL 缓存：同一手机号只查一次 account")
    void shouldCacheResolvedAccountId() {
        when(accountApiAgent.getAccountIdByMobile(MOBILE)).thenReturn(RestResponse.success(9L));

        assertEquals(9L, accountResolver.resolveAccountId(MOBILE));
        assertEquals(9L, accountResolver.resolveAccountId(MOBILE));

        verify(accountApiAgent, times(1)).getAccountIdByMobile(MOBILE);
    }

    @Test
    @DisplayName("手机号为空：不发起查询，直接返回 null")
    void shouldReturnNullForBlankMobile() {
        assertNull(accountResolver.resolveAccountId((String) null));
        assertNull(accountResolver.resolveAccountId("  "));
        verify(accountApiAgent, never()).getAccountIdByMobile(any());
    }

    @Test
    @DisplayName("未认证上下文：解析不出账号，切面拒绝")
    void shouldRejectWhenNotAuthenticated() throws Throwable {
        SecurityContextHolder.clearContext();

        BusinessException ex = assertThrows(BusinessException.class,
                () -> aspect.check(joinPoint, annotation()));
        assertTrue(ex.getMessage().contains("无权限访问"));
        verify(accountApiAgent, never()).getAccountIdByMobile(any());
    }
}
