package com.itxinfei.finance.account.service;

import com.itxinfei.finance.api.account.model.FundRecordDTO;
import com.itxinfei.finance.api.account.model.RechargeCmdDTO;
import com.itxinfei.finance.api.account.model.WithdrawCmdDTO;

/**
 * 充值/提现（FR-107/108）。
 *
 * <p>本批为同步受理口径：本地校验通过后调用存管指令，按存管同步结果落记录与流水；
 * 异步通知消费与补偿查询不在本批范围。
 */
public interface FundService {

    /**
     * 充值（FR-107）：仅限本人已绑定银行卡，支付密码校验通过后提交存管。
     */
    FundRecordDTO recharge(String mobile, RechargeCmdDTO cmd);

    /**
     * 提现（FR-108）：仅限本人已绑定银行卡，支付密码 + 短信验证码，余额与限额校验。
     */
    FundRecordDTO withdraw(String mobile, WithdrawCmdDTO cmd);
}
