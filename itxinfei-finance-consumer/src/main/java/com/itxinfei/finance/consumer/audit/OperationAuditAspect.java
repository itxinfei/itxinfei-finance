package com.itxinfei.finance.consumer.audit;

import com.alibaba.fastjson2.JSON;
import com.itxinfei.finance.api.account.model.LoginUser;
import com.itxinfei.finance.api.security.JwtUserContext;
import com.itxinfei.finance.consumer.audit.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作审计切面（FR-132）：拦截 {@link OperationAudit} 标注的方法，成功/失败都落一条哈希链日志。
 *
 * <p>操作人取 JWT 的 mobile（缺失时退到 username）；目标为「类名.方法名 + 参数摘要」，
 * 参数摘要默认截断 200 字符，避免超长文本撑爆字段。
 */
@Slf4j
@Aspect
@Component
public class OperationAuditAspect {

    private static final int TARGET_MAX_LENGTH = 200;

    private final OperationLogService operationLogService;

    public OperationAuditAspect(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @Around("@annotation(operationAudit)")
    public Object around(ProceedingJoinPoint joinPoint, OperationAudit operationAudit) throws Throwable {
        String operator = currentOperator();
        String target = buildTarget(joinPoint, operationAudit);
        String ip = currentIp();
        try {
            Object result = joinPoint.proceed();
            appendQuietly(operator, operationAudit.action(), target, "SUCCESS", ip);
            return result;
        } catch (Throwable ex) {
            appendQuietly(operator, operationAudit.action(), target, "FAIL:" + shortMessage(ex), ip);
            throw ex;
        }
    }

    /**
     * 审计写入失败不得影响业务主流程。
     */
    private void appendQuietly(String operator, String action, String target, String result, String ip) {
        try {
            operationLogService.append(operator, action, target, result, ip);
        } catch (Exception e) {
            log.error("操作审计写入失败：action={}, target={}, err={}", action, target, e.getMessage());
        }
    }

    private String buildTarget(ProceedingJoinPoint joinPoint, OperationAudit operationAudit) {
        String method = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        if (!operationAudit.recordParams()) {
            return method;
        }
        String params;
        try {
            params = JSON.toJSONString(joinPoint.getArgs());
        } catch (Exception e) {
            params = "参数序列化失败";
        }
        String full = method + "(" + params + ")";
        return full.length() <= TARGET_MAX_LENGTH ? full : full.substring(0, TARGET_MAX_LENGTH) + "...";
    }

    private String currentOperator() {
        LoginUser user = JwtUserContext.getUser();
        if (user == null) {
            return "anonymous";
        }
        if (user.getMobile() != null && !user.getMobile().trim().isEmpty()) {
            return user.getMobile();
        }
        return user.getUsername() == null ? "anonymous" : user.getUsername();
    }

    private String currentIp() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "";
        }
        String ip = ((ServletRequestAttributes) attributes).getRequest().getRemoteAddr();
        return ip == null ? "" : ip;
    }

    private String shortMessage(Throwable ex) {
        String message = ex.getMessage();
        if (message == null || message.isEmpty()) {
            message = ex.getClass().getSimpleName();
        }
        return message.length() <= 100 ? message : message.substring(0, 100);
    }
}
