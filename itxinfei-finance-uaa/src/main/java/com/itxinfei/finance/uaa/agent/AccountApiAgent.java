package com.itxinfei.finance.uaa.agent;

import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountLoginDTO;
import com.itxinfei.finance.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// url 留空（默认）时仍走服务发现；本地/单机联调可经 -Ditxinfei-finance.account.url 直连账户服务
@FeignClient(value = "itxinfei-finance-account", url = "${itxinfei-finance.account.url:}")
public interface AccountApiAgent {

    @PostMapping(value = "/account/l/accounts/session")
    RestResponse<AccountDTO> login(@RequestBody AccountLoginDTO accountLoginDTO);
}
