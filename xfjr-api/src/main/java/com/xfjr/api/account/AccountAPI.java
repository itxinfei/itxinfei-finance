package com.xfjr.api;


import com.xfjr.api.account.model.AccountAssetDTO;
import com.xfjr.api.account.model.AccountDTO;
import com.xfjr.api.account.model.AccountFlowDTO;
import com.xfjr.api.account.model.AccountLoginDTO;
import com.xfjr.api.account.model.AccountRegisterDTO;
import com.xfjr.common.domain.PageVO;
import com.xfjr.common.domain.RestResponse;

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
}
