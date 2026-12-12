package com.itxinfei.finance.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.finance.account.entity.AccountFlow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 账户账变流水 Mapper（FR-106）
 */
public interface AccountFlowMapper extends BaseMapper<AccountFlow> {

    /**
     * 资产总览聚合：笔数、累计收入、累计支出、最近一次变动后余额快照。
     */
    @Select("SELECT COUNT(*) AS FLOW_COUNT, "
            + "IFNULL(SUM(CASE WHEN DIRECTION = 1 THEN AMOUNT ELSE 0 END), 0) AS TOTAL_INCOME, "
            + "IFNULL(SUM(CASE WHEN DIRECTION = -1 THEN AMOUNT ELSE 0 END), 0) AS TOTAL_EXPENSE, "
            + "(SELECT BALANCE_AFTER FROM account_flow WHERE ACCOUNT_ID = #{accountId} "
            + " ORDER BY CREATE_DATE DESC, ID DESC LIMIT 1) AS BALANCE_AFTER "
            + "FROM account_flow WHERE ACCOUNT_ID = #{accountId}")
    Map<String, Object> aggregateAsset(@Param("accountId") Long accountId);
}
