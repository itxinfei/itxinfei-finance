package com.itxinfei.finance.account.service;

import com.itxinfei.finance.api.account.model.PayPasswordCmdDTO;
import com.itxinfei.finance.api.account.model.PayPasswordResetDTO;

/**
 * 支付密码（FR-105）。
 */
public interface PayPasswordService {

    /**
     * 首次设置支付密码。
     * @param mobile 当前登录手机号
     * @param cmd    新密码与确认密码
     */
    void set(String mobile, PayPasswordCmdDTO cmd);

    /**
     * 修改支付密码（需校验原密码）。
     * @param mobile 当前登录手机号
     * @param cmd    原密码、新密码与确认密码
     */
    void update(String mobile, PayPasswordCmdDTO cmd);

    /**
     * 校验支付密码；连续错误达上限锁定 1 小时。
     * @param mobile   当前登录手机号
     * @param password 待校验密码
     */
    void verify(String mobile, String password);

    /**
     * 找回支付密码：实名信息 + 短信验证码。
     * @param mobile 当前登录手机号
     * @param dto    姓名、证件号、短信标识/验证码与新密码
     */
    void reset(String mobile, PayPasswordResetDTO dto);
}
