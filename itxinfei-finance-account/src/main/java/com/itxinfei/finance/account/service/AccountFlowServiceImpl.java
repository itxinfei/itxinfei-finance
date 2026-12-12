package com.itxinfei.finance.account.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.finance.api.account.model.AccountAssetDTO;
import com.itxinfei.finance.api.account.model.AccountFlowDTO;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.entity.AccountFlow;
import com.itxinfei.finance.account.mapper.AccountFlowMapper;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.common.domain.PageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 账户账变流水实现（FR-106）。
 */
@Slf4j
@Service
public class AccountFlowServiceImpl implements AccountFlowService {

    /** 分页大小上限，避免单次拉取过多。 */
    private static final int MAX_PAGE_SIZE = 200;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Override
    public void saveFlow(Long accountId, String bizType, BigDecimal amount, Integer direction,
                         BigDecimal balanceAfter, String bizNo, String remark) {
        if (accountId == null || bizNo == null || bizNo.isBlank()) {
            log.warn("账变流水缺 accountId 或 bizNo，跳过：accountId={}, bizNo={}", accountId, bizNo);
            return;
        }
        Long exists = accountFlowMapper.selectCount(Wrappers.<AccountFlow>lambdaQuery()
                .eq(AccountFlow::getBizNo, bizNo));
        if (exists != null && exists > 0) {
            log.info("账变流水已存在，幂等跳过 bizNo={}", bizNo);
            return;
        }
        AccountFlow flow = new AccountFlow();
        flow.setAccountId(accountId);
        flow.setBizType(bizType);
        flow.setAmount(amount);
        flow.setDirection(direction);
        flow.setBalanceAfter(balanceAfter);
        flow.setBizNo(bizNo);
        flow.setRemark(remark);
        flow.setCreateDate(LocalDateTime.now());
        try {
            accountFlowMapper.insert(flow);
        } catch (DuplicateKeyException e) {
            // 并发幂等：通知线程与 HTTP 线程可能同时写同一 bizNo，
            // 后到的一方不再报错，仅在快照缺失时补写 BALANCE_AFTER。
            if (balanceAfter != null) {
                accountFlowMapper.update(null, Wrappers.<AccountFlow>lambdaUpdate()
                        .eq(AccountFlow::getBizNo, bizNo)
                        .isNull(AccountFlow::getBalanceAfter)
                        .set(AccountFlow::getBalanceAfter, balanceAfter));
            }
            log.info("账变流水已存在（并发写入），幂等处理 bizNo={}", bizNo);
        }
    }

    @Override
    public PageVO<AccountFlowDTO> queryRecords(Long accountId, String bizType, LocalDateTime start,
                                               LocalDateTime end, Integer pageNo, Integer pageSize) {
        int safePageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int safePageSize = (pageSize == null || pageSize < 1) ? 20 : Math.min(pageSize, MAX_PAGE_SIZE);
        int offset = (safePageNo - 1) * safePageSize;

        LambdaQueryWrapper<AccountFlow> wrapper = Wrappers.<AccountFlow>lambdaQuery()
                .eq(AccountFlow::getAccountId, accountId)
                .eq(bizType != null && !bizType.isBlank(), AccountFlow::getBizType, bizType)
                .ge(start != null, AccountFlow::getCreateDate, start)
                .le(end != null, AccountFlow::getCreateDate, end)
                .orderByDesc(AccountFlow::getCreateDate)
                .last("LIMIT " + offset + ", " + safePageSize);

        List<AccountFlow> rows = accountFlowMapper.selectList(wrapper);
        List<AccountFlowDTO> content = new ArrayList<>();
        for (AccountFlow row : rows) {
            content.add(toDto(row));
        }

        Long total = accountFlowMapper.selectCount(Wrappers.<AccountFlow>lambdaQuery()
                .eq(AccountFlow::getAccountId, accountId)
                .eq(bizType != null && !bizType.isBlank(), AccountFlow::getBizType, bizType)
                .ge(start != null, AccountFlow::getCreateDate, start)
                .le(end != null, AccountFlow::getCreateDate, end));

        PageVO<AccountFlowDTO> pageVO = new PageVO<>();
        pageVO.setContent(content);
        pageVO.setTotal(total == null ? 0 : total);
        pageVO.setPageNo(safePageNo);
        pageVO.setPageSize(safePageSize);
        return pageVO;
    }

    @Override
    public AccountAssetDTO getAsset(Long accountId) {
        AccountAssetDTO asset = new AccountAssetDTO();
        asset.setAccountId(accountId);
        asset.setTotalIncome(BigDecimal.ZERO);
        asset.setTotalExpense(BigDecimal.ZERO);
        Map<String, Object> agg = accountFlowMapper.aggregateAsset(accountId);
        if (agg != null) {
            asset.setFlowCount(toLong(agg.get("FLOW_COUNT")));
            asset.setTotalIncome(toDecimal(agg.get("TOTAL_INCOME")));
            asset.setTotalExpense(toDecimal(agg.get("TOTAL_EXPENSE")));
            asset.setBalanceAfter(toDecimal(agg.get("BALANCE_AFTER")));
        } else {
            asset.setFlowCount(0L);
        }
        return asset;
    }

    @Override
    public AccountAssetDTO getMyAccount() {
        Long accountId = currentAccountId();
        return accountId == null ? null : getAsset(accountId);
    }

    @Override
    public PageVO<AccountFlowDTO> getMyAccountRecords(String bizType, LocalDateTime start, LocalDateTime end,
                                                        Integer pageNo, Integer pageSize) {
        Long accountId = currentAccountId();
        if (accountId == null) {
            PageVO<AccountFlowDTO> empty = new PageVO<>();
            empty.setContent(new ArrayList<>());
            empty.setTotal(0);
            empty.setPageNo((pageNo == null || pageNo < 1) ? 1 : pageNo);
            empty.setPageSize((pageSize == null || pageSize < 1) ? 20 : Math.min(pageSize, MAX_PAGE_SIZE));
            return empty;
        }
        return queryRecords(accountId, bizType, start, end, pageNo, pageSize);
    }

    /**
     * 从安全上下文的 JWT 取 mobile，再映射账户标识。
     */
    private Long currentAccountId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return null;
        }
        return getAccountIdByMobile(jwt.getClaimAsString("mobile"));
    }

    @Override
    public Long getAccountIdByMobile(String mobile) {
        if (mobile == null || mobile.isBlank()) {
            return null;
        }
        Account account = accountMapper.selectOne(Wrappers.<Account>lambdaQuery()
                .eq(Account::getMobile, mobile)
                .last("LIMIT 1"));
        return account == null ? null : account.getId();
    }

    private AccountFlowDTO toDto(AccountFlow row) {
        AccountFlowDTO dto = new AccountFlowDTO();
        dto.setId(row.getId());
        dto.setAccountId(row.getAccountId());
        dto.setBizType(row.getBizType());
        dto.setAmount(row.getAmount());
        dto.setDirection(row.getDirection());
        dto.setBalanceAfter(row.getBalanceAfter());
        dto.setBizNo(row.getBizNo());
        dto.setRemark(row.getRemark());
        dto.setCreateDate(row.getCreateDate());
        return dto;
    }

    private Long toLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null) {
            return null;
        }
        return value instanceof BigDecimal ? (BigDecimal) value : new BigDecimal(value.toString());
    }
}
