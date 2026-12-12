package com.itxinfei.finance.consumer.agent;

import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountRegisterDTO;
import com.itxinfei.finance.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value="itxinfei-finance-account")
public interface AccountApiAgent {

    @PostMapping(value = "/account/l/accounts")
    RestResponse<AccountDTO> register(@RequestBody AccountRegisterDTO accountRegisterDTO);

    /**
     * 按手机号查询账号 ID（内部端点，供 RBAC 权限校验解析账号）。
     */
    @GetMapping(value = "/account/l/accounts/by-mobile")
    RestResponse<Long> getAccountIdByMobile(@RequestParam("mobile") String mobile);
}
