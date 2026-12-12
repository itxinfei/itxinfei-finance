package com.itxinfei.finance.account.service;

import com.itxinfei.finance.api.account.model.AccountAssetDTO;
import com.itxinfei.finance.api.account.model.AccountFlowDTO;
import com.itxinfei.finance.common.domain.PageVO;

import java.time.LocalDateTime;

/**
 * 账户账变流水（FR-106）。
 *
 * <p>只记录平台侧账变事实；余额真值在银行存管域（平台不接触资金）。</p>
 */
public interface AccountFlowService {

    /**
     * 写入一条账变流水，业务流水号重复时跳过（幂等）。
     *
     * @param accountId    账户标识
     * @param bizType      业务类型
     * @param amount       变动金额（正数）
     * @param direction    方向 1=收入 -1=支出
     * @param balanceAfter 变动后余额快照
     * @param bizNo        业务流水号
     * @param remark       备注
     */
    void saveFlow(Long accountId, String bizType, java.math.BigDecimal amount, Integer direction,
                  java.math.BigDecimal balanceAfter, String bizNo, String remark);

    /**
     * 按类型与时间范围分页查询流水（FR-106 AC3）。
     *
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数，最大 200
     */
    PageVO<AccountFlowDTO> queryRecords(Long accountId, String bizType, LocalDateTime start,
                                        LocalDateTime end, Integer pageNo, Integer pageSize);

    /**
     * 资产总览（本地口径汇总）。
     */
    AccountAssetDTO getAsset(Long accountId);

    /**
     * 当前登录用户的资产总览（FR-106）；未找到账户时返回 null。
     */
    AccountAssetDTO getMyAccount();

    /**
     * 当前登录用户的账变流水分页查询；未找到账户时返回空页。
     */
    PageVO<AccountFlowDTO> getMyAccountRecords(String bizType, LocalDateTime start, LocalDateTime end,
                                                Integer pageNo, Integer pageSize);

    /**
     * 按手机号查账户标识；不存在返回 null。
     */
    Long getAccountIdByMobile(String mobile);
}
