package com.itxinfei.finance.consumer.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作审计注解（FR-132 AC1）：标注在管理端写操作上，由 OperationAuditAspect 自动追加 operation_log。
 *
 * <p>审计写入失败只记日志、不影响主流程；动作名在同一模块内保持唯一且语义稳定，
 * 便于按操作人/动作检索（AC3）。
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationAudit {

    /** 动作名称，例如「创建角色」「绑定账号角色」 */
    String action();

    /** 关联权限编码（可选，用于审计回溯权限点） */
    String code() default "";

    /** 是否记录方法参数摘要（默认记录，敏感接口可关闭） */
    boolean recordParams() default true;
}
