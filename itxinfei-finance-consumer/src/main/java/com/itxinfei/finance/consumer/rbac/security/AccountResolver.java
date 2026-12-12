package com.itxinfei.finance.consumer.rbac.security;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.itxinfei.finance.api.account.model.LoginUser;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.agent.AccountApiAgent;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 登录用户 → 账号 ID 解析器（RBAC 闭环共用）。
 *
 * <p>JWT 只携带 mobile/username，RBAC 的 account_role 以 account.id 关联，因此需要这一步转换。
 * 结果按短 TTL 缓存；查询失败也缓存为空值，避免下游抖动时每次请求都打 account 服务。
 */
@Slf4j
@Component
public class AccountResolver {

    private static final long CACHE_TTL_MINUTES = 5L;
    private static final int CACHE_MAX_SIZE = 1000;

    private final AccountApiAgent accountApiAgent;

    private final Cache<String, Optional<Long>> accountIdCache = CacheBuilder.newBuilder()
            .expireAfterWrite(CACHE_TTL_MINUTES, TimeUnit.MINUTES)
            .maximumSize(CACHE_MAX_SIZE)
            .build();

    public AccountResolver(AccountApiAgent accountApiAgent) {
        this.accountApiAgent = accountApiAgent;
    }

    /**
     * 解析当前登录账号 ID。
     * @param user 当前登录用户
     * @return 账号 ID；无手机号或账号不存在返回 null
     */
    public Long resolveAccountId(LoginUser user) {
        if (user == null || isBlank(user.getMobile())) {
            return null;
        }
        return resolveAccountId(user.getMobile());
    }

    /**
     * 按手机号解析账号 ID。
     * @param mobile 手机号
     * @return 账号 ID；查询失败或不存在返回 null
     */
    public Long resolveAccountId(String mobile) {
        if (isBlank(mobile)) {
            return null;
        }
        Optional<Long> cached = accountIdCache.getIfPresent(mobile);
        if (cached != null) {
            return cached.orElse(null);
        }
        Optional<Long> resolved = queryAccountId(mobile);
        accountIdCache.put(mobile, resolved);
        return resolved.orElse(null);
    }

    private Optional<Long> queryAccountId(String mobile) {
        try {
            RestResponse<Long> response = accountApiAgent.getAccountIdByMobile(mobile);
            return response == null ? Optional.empty() : Optional.ofNullable(response.getResult());
        } catch (Exception e) {
            log.error("按手机号查询账号失败，fail closed：mobile={}, err={}", mobile, e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
