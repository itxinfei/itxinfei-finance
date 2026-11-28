package com.xfjr.account.service;

import com.xfjr.account.entity.Account;
import com.xfjr.api.account.model.AccountDTO;
import com.xfjr.api.account.model.AccountLoginDTO;
import com.xfjr.api.account.model.AccountRegisterDTO;
import com.xfjr.common.domain.RestResponse;
import com.baomidou.mybatisplus.spring.service.IService;


public interface AccountService extends IService<Account> {

    RestResponse getSMSCode(String mobile);

    Integer checkMobile(String mobile, String key, String code);

    AccountDTO register(AccountRegisterDTO accountRegisterDTO);

    AccountDTO login(AccountLoginDTO accountLoginDTO);

    /**
     * 按手机号查询账号 ID（内部端点用）。
     * @param mobile 手机号
     * @return 账号 ID；不存在返回 null
     */
    Long getAccountIdByMobile(String mobile);
}
