package com.itxinfei.finance.api;


import com.itxinfei.finance.api.account.model.AccountAssetDTO;
import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountFlowDTO;
import com.itxinfei.finance.api.account.model.AccountLoginDTO;
import com.itxinfei.finance.api.account.model.AccountRegisterDTO;
import com.itxinfei.finance.api.account.model.FundRecordDTO;
import com.itxinfei.finance.api.account.model.PayPasswordCmdDTO;
import com.itxinfei.finance.api.account.model.PayPasswordResetDTO;
import com.itxinfei.finance.api.account.model.RechargeCmdDTO;
import com.itxinfei.finance.api.account.model.WithdrawCmdDTO;
import com.itxinfei.finance.common.domain.PageVO;
import com.itxinfei.finance.common.domain.RestResponse;

import java.time.LocalDateTime;

public interface AccountAPI {

    /**
     * 获取短信验证码
     * @param mobile 手机号
     * @return
     */
    RestResponse getSMSCode(String mobile);


    /**
     * 校验手机号和验证码
     * @param mobile 手机号
     * @param key  校验标识
     * @param code 验证码
     * @return
     */
    RestResponse<Integer> checkMobile(String mobile,String key,String code);

    /**
     * 注册 保存信息
     * @param accountRegisterDTO
     * @return
     */
    RestResponse<AccountDTO> register(AccountRegisterDTO accountRegisterDTO);

    /**
     * 用户登录
     * @param accountLoginDTO 封装用户登录信息
     * @return
     */
    RestResponse<AccountDTO>  login(AccountLoginDTO accountLoginDTO);

    /**
     * 我的资产总览（FR-106）：本地账变汇总口径，真实余额以存管为准。
     * @return 资产总览
     */
    RestResponse<AccountAssetDTO> getMyAccount();

    /**
     * 我的账变流水分页查询（FR-106）。
     * @param bizType  业务类型筛选，可为空
     * @param start    起始时间，可为空
     * @param end      结束时间，可为空
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数，最大 200
     * @return 分页结果
     */
    RestResponse<PageVO<AccountFlowDTO>> getMyAccountRecords(String bizType, LocalDateTime start,
                                                              LocalDateTime end, Integer pageNo, Integer pageSize);

    /**
     * 按手机号查询账号 ID（内部端点，供用户中心 RBAC 权限校验解析账号）。
     * @param mobile 手机号
     * @return 账号 ID；账号不存在时返回 null
     */
    RestResponse<Long> getAccountIdByMobile(String mobile);

    /**
     * 首次设置支付密码（FR-105）。
     * @param cmd 新密码与确认密码
     * @return 是否设置成功
     */
    RestResponse<Boolean> setPayPassword(PayPasswordCmdDTO cmd);

    /**
     * 修改支付密码（FR-105）：需先校验原支付密码。
     * @param cmd 原密码、新密码与确认密码
     * @return 是否修改成功
     */
    RestResponse<Boolean> updatePayPassword(PayPasswordCmdDTO cmd);

    /**
     * 校验支付密码（FR-105）：连续错误达上限锁定 1 小时。
     * @param password 待校验的支付密码
     * @return 是否校验通过
     */
    RestResponse<Boolean> verifyPayPassword(String password);

    /**
     * 找回支付密码（FR-105）：实名信息 + 短信验证码。
     * @param dto 姓名、证件号、短信标识/验证码与新密码
     * @return 是否重置成功
     */
    RestResponse<Boolean> resetPayPassword(PayPasswordResetDTO dto);

    /**
     * 充值（FR-107）。
     * @param cmd 银行卡号、金额与支付密码
     * @return 受理结果（含请求流水号与处理状态）
     */
    RestResponse<FundRecordDTO> recharge(RechargeCmdDTO cmd);

    /**
     * 提现（FR-108）。
     * @param dto 银行卡号、金额、支付密码与短信验证码
     * @return 受理结果（含请求流水号与处理状态）
     */
    RestResponse<FundRecordDTO> withdraw(WithdrawCmdDTO dto);
}
