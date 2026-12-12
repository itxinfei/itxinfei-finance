package com.itxinfei.finance.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.finance.account.entity.WithdrawRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提现记录 Mapper（FR-108）。
 */
@Mapper
public interface WithdrawRecordMapper extends BaseMapper<WithdrawRecord> {
}
