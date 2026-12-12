package com.itxinfei.finance.consumer.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.consumer.audit.service.OperationLogService;
import java.lang.reflect.Method;
import java.util.Collections;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * 操作审计切面（FR-132）：成功/失败都落日志，审计故障不影响业务主流程。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("操作审计：自动追加与容错")
class OperationAuditAspectTest {

    private static final String MOBILE = "13800138000";

    @Mock
    private OperationLogService operationLogService;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    private OperationAuditAspect aspect;

    @OperationAudit(action = "创建角色", code = "rbac:role:write")
    void withParams(Long id, String name) {
        // no-op
    }

    @OperationAudit(action = "查询列表", code = "", recordParams = false)
    void withoutParams() {
        // no-op
    }

    @BeforeEach
    void setUp() {
        aspect = new OperationAuditAspect(operationLogService);
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(MOBILE)
                .claim("mobile", MOBILE)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(jwt, null, Collections.emptyList()));
        lenient().when(signature.getDeclaringType()).thenReturn((Class) getClass());
        lenient().when(signature.getName()).thenReturn("withParams");
        lenient().when(joinPoint.getSignature()).thenReturn(signature);
        lenient().when(joinPoint.getArgs()).thenReturn(new Object[] { 1L, "name" });
    }

    @org.junit.jupiter.api.AfterEach
    void clearContext() {
        // 安全上下文是 ThreadLocal，必须清理，避免污染同 JVM 内后续用例
        SecurityContextHolder.clearContext();
    }

    private OperationAudit annotationOf(String methodName) throws NoSuchMethodException {
        for (Method method : getClass().getDeclaredMethods()) {
            if (method.getName().equals(methodName)) {
                return method.getAnnotation(OperationAudit.class);
            }
        }
        throw new NoSuchMethodException(methodName);
    }

    private String capturedResult() {
        ArgumentCaptor<String> resultCaptor = ArgumentCaptor.forClass(String.class);
        verify(operationLogService, times(1)).append(eq(MOBILE), any(), any(),
                resultCaptor.capture(), any());
        return resultCaptor.getValue();
    }

    @Test
    @DisplayName("成功：记录 SUCCESS 与操作人手机号")
    void shouldAppendSuccessLog() throws Throwable {
        when(joinPoint.proceed()).thenReturn("done");

        assertEquals("done", aspect.around(joinPoint, annotationOf("withoutParams")));
        assertEquals("SUCCESS", capturedResult());
    }

    @Test
    @DisplayName("失败：记录 FAIL 摘要并原样抛出异常")
    void shouldAppendFailLogAndRethrow() throws Throwable {
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        assertThrows(IllegalStateException.class,
                () -> aspect.around(joinPoint, annotationOf("withoutParams")));
        assertTrue(capturedResult().startsWith("FAIL:"));
    }

    @Test
    @DisplayName("审计写入失败：不影响业务主流程")
    void shouldSwallowAuditFailure() throws Throwable {
        when(joinPoint.proceed()).thenReturn("done");
        doThrow(new IllegalStateException("db down")).when(operationLogService)
                .append(any(), any(), any(), any(), any());

        assertEquals("done", aspect.around(joinPoint, annotationOf("withoutParams")));
    }

    @Test
    @DisplayName("目标含类名.方法名；recordParams=false 时不带参数")
    void shouldBuildTargetPerRecordParamsFlag() throws Throwable {
        when(joinPoint.proceed()).thenReturn(null);

        aspect.around(joinPoint, annotationOf("withParams"));
        ArgumentCaptor<String> withParamsTarget = ArgumentCaptor.forClass(String.class);
        verify(operationLogService).append(eq(MOBILE), eq("创建角色"), withParamsTarget.capture(),
                eq("SUCCESS"), any());
        assertTrue(withParamsTarget.getValue().contains("OperationAuditAspectTest.withParams"));
        assertTrue(withParamsTarget.getValue().contains("1"));

        aspect.around(joinPoint, annotationOf("withoutParams"));
        ArgumentCaptor<String> withoutParamsTarget = ArgumentCaptor.forClass(String.class);
        verify(operationLogService).append(eq(MOBILE), eq("查询列表"),
                withoutParamsTarget.capture(), eq("SUCCESS"), any());
        assertFalse(withoutParamsTarget.getValue().contains("("));
        verify(operationLogService).append(any(), contains("查询列表"), any(), any(), any());
    }
}
