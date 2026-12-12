package com.itxinfei.finance.consumer.rbac.security;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.itxinfei.finance.api.account.model.LoginUser;
import com.itxinfei.finance.api.security.JwtUserContext;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.consumer.common.ConsumerErrorCode;
import com.itxinfei.finance.consumer.rbac.service.RbacService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 权限校验切面：拦截 {@link RequirePrivilege} 标注的方法。
 *
 * <p>账号解析链路：JWT 的 mobile → itxinfei-finance-account 按手机号查账号 ID（Guava 缓存 5 分钟）。
 * 判定链路：账号 ID + 权限编码 → RBAC 六表（缓存 5 分钟，权限变更最多延迟一个 TTL 生效）。
 *
 * <p>任何一环缺失（无 JWT、无手机号、账号不存在、查询失败）一律拒绝，不做放行兜底。
 */
@Slf4j
@Aspect
@Component
public class PrivilegeGuardAspect {

    /** 缓存有效期：权限与账号映射都按短 TTL 缓存，权限调整后最快 5 分钟内全节点生效 */
    private static final long CACHE_TTL_MINUTES = 5L;
    private static final int PERMISSION_CACHE_MAX = 5000;

    private final RbacService rbacService;
    private final AccountResolver accountResolver;

    private final Cache<String, Boolean> permissionCache = CacheBuilder.newBuilder()
            .expireAfterWrite(CACHE_TTL_MINUTES, TimeUnit.MINUTES)
            .maximumSize(PERMISSION_CACHE_MAX)
            .build();

    public PrivilegeGuardAspect(RbacService rbacService, AccountResolver accountResolver) {
        this.rbacService = rbacService;
        this.accountResolver = accountResolver;
    }

    @Around("@annotation(requirePrivilege)")
    public Object check(ProceedingJoinPoint joinPoint, RequirePrivilege requirePrivilege) throws Throwable {
        String code = requirePrivilege.value();
        LoginUser user = JwtUserContext.getUser();
        Long accountId = resolveAccountId(user);
        if (accountId == null) {
            log.warn("权限校验拒绝：无法识别账号，code={}", code);
            throw new BusinessException(ConsumerErrorCode.E_140501, "无权限访问: " + code);
        }
        if (!hasAuthority(accountId, code)) {
            log.warn("权限校验拒绝：accountId={}, code={}", accountId, code);
            throw new BusinessException(ConsumerErrorCode.E_140501, "无权限访问: " + code);
        }
        return joinPoint.proceed();
    }

    /**
     * 解析当前登录账号 ID。
     * @param user 当前登录用户（未认证时为空对象）
     * @return 账号 ID；无法解析返回 null（调用方按拒绝处理）
     */
    private Long resolveAccountId(LoginUser user) {
        return accountResolver.resolveAccountId(user);
    }

    private boolean hasAuthority(Long accountId, String code) {
        String cacheKey = accountId + ":" + code;
        Boolean cached = permissionCache.getIfPresent(cacheKey);
        if (cached != null) {
            return cached;
        }
        boolean allowed;
        try {
            allowed = rbacService.hasAuthority(accountId, code);
        } catch (Exception e) {
            log.error("权限查询失败，fail closed：accountId={}, code={}, err={}", accountId, code, e.getMessage());
            allowed = false;
        }
        permissionCache.put(cacheKey, allowed);
        return allowed;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
