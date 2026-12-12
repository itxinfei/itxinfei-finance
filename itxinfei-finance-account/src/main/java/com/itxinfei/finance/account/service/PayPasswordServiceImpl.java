package com.itxinfei.finance.account.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.itxinfei.finance.account.client.ConsumerProfileClient;
import com.itxinfei.finance.account.common.AccountErrorCode;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.api.account.model.PayPasswordCmdDTO;
import com.itxinfei.finance.api.account.model.PayPasswordResetDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 支付密码实现（FR-105）。
 *
 * <p>口径：BCrypt 散列存储；首次设置后不得重复设置；修改/校验复用同一验密入口，
 * 连续错误 {@value #MAX_ERRORS} 次锁定 {@value #LOCK_MINUTES} 分钟；
 * 找回需实名录入与用户中心留档一致且短信验证码通过。所有失败均抛业务异常，由全局处理器包装响应。
 */
@Slf4j
@Service
public class PayPasswordServiceImpl implements PayPasswordService {

    /** 连续错误上限，达到即锁定。 */
    private static final int MAX_ERRORS = 5;
    /** 锁定时长（分钟）。 */
    private static final long LOCK_MINUTES = 60;
    /** 支付密码规则：6 位数字。 */
    private static final String PASSWORD_PATTERN = "\\d{6}";

    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private PasswordEncoder payPasswordEncoder;
    @Autowired
    private ConsumerProfileClient consumerProfileClient;
    @Autowired
    private SmsService smsService;

    @Override
    public void set(String mobile, PayPasswordCmdDTO cmd) {
        Account account = currentAccount(mobile);
        if (StringUtils.hasText(account.getPayPassword())) {
            throw new BusinessException(AccountErrorCode.E_130602);
        }
        String password = validateNewPassword(account, cmd);
        account.setPayPassword(payPasswordEncoder.encode(password));
        accountMapper.updateById(account);
    }

    @Override
    public void update(String mobile, PayPasswordCmdDTO cmd) {
        Account account = currentAccount(mobile);
        if (!StringUtils.hasText(account.getPayPassword())) {
            throw new BusinessException(AccountErrorCode.E_130601);
        }
        // 原密码走与校验一致的锁定计数，防止绕过 verify 接口暴力尝试
        checkPassword(account, cmd.getOldPassword());
        String password = validateNewPassword(account, cmd);
        account.setPayPassword(payPasswordEncoder.encode(password));
        clearErrorState(account);
        accountMapper.updateById(account);
    }

    @Override
    public void verify(String mobile, String password) {
        Account account = currentAccount(mobile);
        if (!StringUtils.hasText(account.getPayPassword())) {
            throw new BusinessException(AccountErrorCode.E_130601);
        }
        checkPassword(account, password);
    }

    @Override
    public void reset(String mobile, PayPasswordResetDTO dto) {
        Account account = currentAccount(mobile);
        // 1. 实名录入须与用户中心留档一致（查不到实名录入一律拒绝，fail closed）
        ConsumerDTO profile = consumerProfileClient.getByMobile(mobile);
        if (profile == null || !equalsIgnoreBlank(profile.getFullname(), dto.getFullname())
                || !equalsIgnoreBlank(profile.getIdNumber(), dto.getIdNumber())) {
            log.warn("找回支付密码实名校验未通过 mobile={}", mobile);
            throw new BusinessException(AccountErrorCode.E_130608);
        }
        // 2. 短信验证码
        smsService.verifySmsCode(dto.getSmsKey(), dto.getSmsCode());
        // 3. 新密码规则
        String password = validateNewPassword(account, dto);
        account.setPayPassword(payPasswordEncoder.encode(password));
        clearErrorState(account);
        accountMapper.updateById(account);
    }

    /**
     * 按手机号取账号；不存在即未注册。
     */
    private Account currentAccount(String mobile) {
        Account account = accountMapper.selectOne(new QueryWrapper<Account>().eq("MOBILE", mobile));
        if (account == null) {
            throw new BusinessException(AccountErrorCode.E_130104);
        }
        return account;
    }

    /**
     * 校验并返回可用的新密码：格式、两次输入一致、不得与登录密码相同。
     */
    private String validateNewPassword(Account account, PayPasswordCmdDTO cmd) {
        return validateNewPassword(account, cmd.getPassword(), cmd.getConfirmPassword());
    }

    private String validateNewPassword(Account account, PayPasswordResetDTO dto) {
        return validateNewPassword(account, dto.getPassword(), dto.getConfirmPassword());
    }

    private String validateNewPassword(Account account, String password, String confirmPassword) {
        if (!StringUtils.hasText(password) || !password.matches(PASSWORD_PATTERN)) {
            throw new BusinessException(AccountErrorCode.E_130609);
        }
        if (!password.equals(confirmPassword)) {
            throw new BusinessException(AccountErrorCode.E_130606);
        }
        if (StringUtils.hasText(account.getPassword())
                && PasswordUtil.verify(password, account.getPassword())) {
            throw new BusinessException(AccountErrorCode.E_130605);
        }
        return password;
    }

    /**
     * 验密：锁定中直接拒绝；成功清零计数；失败累计并在达上限时锁定。
     */
    private void checkPassword(Account account, String input) {
        if (!StringUtils.hasText(input)) {
            throw new BusinessException(AccountErrorCode.E_130603);
        }
        LocalDateTime now = LocalDateTime.now();
        if (account.getPayPwdLockTime() != null && account.getPayPwdLockTime().isAfter(now)) {
            // 全局异常处理器按枚举描述返回，这里不追加动态文案
            throw new BusinessException(AccountErrorCode.E_130604);
        }
        if (payPasswordEncoder.matches(input, account.getPayPassword())) {
            if (account.getPayPwdErrorCount() != null && account.getPayPwdErrorCount() > 0) {
                clearErrorState(account);
                accountMapper.updateById(account);
            }
            return;
        }
        int count = (account.getPayPwdErrorCount() == null ? 0 : account.getPayPwdErrorCount()) + 1;
        if (count >= MAX_ERRORS) {
            account.setPayPwdErrorCount(0);
            account.setPayPwdLockTime(now.plusMinutes(LOCK_MINUTES));
            accountMapper.updateById(account);
            log.warn("支付密码连续错误 {} 次，账号 {} 锁定 {} 分钟", MAX_ERRORS, account.getId(), LOCK_MINUTES);
            throw new BusinessException(AccountErrorCode.E_130604);
        }
        account.setPayPwdErrorCount(count);
        accountMapper.updateById(account);
        throw new BusinessException(AccountErrorCode.E_130603);
    }

    /**
     * 显式清空错误计数与锁定时间（updateById 不会把 null 列刷库）。
     */
    private void clearErrorState(Account account) {
        UpdateWrapper<Account> wrapper = new UpdateWrapper<>();
        wrapper.eq("ID", account.getId())
                .set("PAY_PWD_ERROR_COUNT", 0)
                .set("PAY_PWD_LOCK_TIME", null);
        accountMapper.update(null, wrapper);
        account.setPayPwdErrorCount(0);
        account.setPayPwdLockTime(null);
    }

    private boolean equalsIgnoreBlank(String left, String right) {
        return left != null && right != null && left.trim().equals(right.trim());
    }
}
