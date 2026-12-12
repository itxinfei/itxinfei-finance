package com.itxinfei.finance.consumer.rbac.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法级权限校验（FR-131 AC2）。
 *
 * <p>标注在管理端接口上，要求当前登录账号具备指定权限编码；由 {@link PrivilegeGuardAspect}
 * 统一判定，无权限抛 {@code E_140501}。权限真值来自 p2p_consumer 的 RBAC 六表，
 * 不采信 JWT 中的权限副本（认证中心不再写死权限）。
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePrivilege {

    /** 权限编码，与 privilege.CODE 一致，例如 consumer:user:list */
    String value();
}
