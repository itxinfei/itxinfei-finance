package com.itxinfei.finance.account.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.finance.account.client.ConsumerProfileClient;
import com.itxinfei.finance.account.common.AccountErrorCode;
import com.itxinfei.finance.account.entity.Account;
import com.itxinfei.finance.account.mapper.AccountMapper;
import com.itxinfei.finance.api.account.model.PayPasswordCmdDTO;
import com.itxinfei.finance.api.account.model.PayPasswordResetDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.util.PasswordUtil;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * FR-105 支付密码：设置/修改/校验/找回与错误锁定。
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("支付密码：设置、校验与锁定")
class PayPasswordServiceTest {

    private static final String MOBILE = "13800138000";
    private static final String PAY_PASSWORD = "123456";

    @Mock
    private AccountMapper accountMapper;
    @Mock
    private ConsumerProfileClient consumerProfileClient;
    @Mock
    private SmsService smsService;

    private PasswordEncoder passwordEncoder;
    private PayPasswordService payPasswordService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        payPasswordService = new PayPasswordServiceImpl();
        ReflectionTestUtils.setField(payPasswordService, "accountMapper", accountMapper);
        ReflectionTestUtils.setField(payPasswordService, "payPasswordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(payPasswordService, "consumerProfileClient", consumerProfileClient);
        ReflectionTestUtils.setField(payPasswordService, "smsService", smsService);
    }

    private Account account(String payPassword, String loginPassword) {
        Account account = new Account();
        account.setId(1L);
        account.setMobile(MOBILE);
        account.setPayPassword(payPassword);
        account.setPayPwdErrorCount(0);
        account.setPayPwdLockTime(null);
        account.setPassword(loginPassword);
        return account;
    }

    private PayPasswordCmdDTO cmd(String password, String confirmPassword) {
        PayPasswordCmdDTO dto = new PayPasswordCmdDTO();
        dto.setPassword(password);
        dto.setConfirmPassword(confirmPassword);
        return dto;
    }

    private BusinessException expectError(Runnable action) {
        return assertThrows(BusinessException.class, action::run);
    }

    @Test
    @DisplayName("首次设置成功，BCrypt 落库")
    void shouldSetPayPasswordWhenUnset() {
        Account account = account(null, PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        payPasswordService.set(MOBILE, cmd(PAY_PASSWORD, PAY_PASSWORD));

        assertTrue(account.getPayPassword().startsWith("$2"), "应以 BCrypt 散列存储");
        assertTrue(passwordEncoder.matches(PAY_PASSWORD, account.getPayPassword()));
        verify(accountMapper).updateById(account);
    }

    @Test
    @DisplayName("重复设置被拒绝")
    void shouldRejectSecondSet() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.set(MOBILE, cmd("654321", "654321")));

        assertEquals(AccountErrorCode.E_130602, e.getErrorCode());
        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("非 6 位数字被拒绝")
    void shouldRejectMalformedPassword() {
        Account account = account(null, PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.set(MOBILE, cmd("abc123", "abc123")));

        assertEquals(AccountErrorCode.E_130609, e.getErrorCode());
        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("两次输入不一致被拒绝")
    void shouldRejectMismatchedConfirm() {
        Account account = account(null, PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.set(MOBILE, cmd(PAY_PASSWORD, "654321")));

        assertEquals(AccountErrorCode.E_130606, e.getErrorCode());
        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("与登录密码相同被拒绝")
    void shouldRejectSameAsLoginPassword() {
        Account account = account(null, PasswordUtil.generate(PAY_PASSWORD));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.set(MOBILE, cmd(PAY_PASSWORD, PAY_PASSWORD)));

        assertEquals(AccountErrorCode.E_130605, e.getErrorCode());
        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("校验成功清零错误计数")
    void shouldVerifyAndClearErrorCount() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        account.setPayPwdErrorCount(2);
        when(accountMapper.selectOne(any())).thenReturn(account);

        payPasswordService.verify(MOBILE, PAY_PASSWORD);

        assertEquals(0, account.getPayPwdErrorCount());
        assertNull(account.getPayPwdLockTime());
        verify(accountMapper).update(any(), any());
    }

    @Test
    @DisplayName("未设置时校验被拒绝")
    void shouldRejectVerifyWhenUnset() {
        Account account = account(null, PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.verify(MOBILE, PAY_PASSWORD));

        assertEquals(AccountErrorCode.E_130601, e.getErrorCode());
    }

    @Test
    @DisplayName("连续错误累计并第 5 次锁定")
    void shouldAccumulateErrorAndLockAfterFive() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);

        for (int i = 1; i <= 4; i++) {
            BusinessException e = expectError(() -> payPasswordService.verify(MOBILE, "000000"));
            assertEquals(AccountErrorCode.E_130603, e.getErrorCode());
            assertEquals(i, account.getPayPwdErrorCount());
        }

        BusinessException locked = expectError(() -> payPasswordService.verify(MOBILE, "000000"));
        assertEquals(AccountErrorCode.E_130604, locked.getErrorCode());
        assertNotNull(account.getPayPwdLockTime());
        assertTrue(account.getPayPwdLockTime().isAfter(LocalDateTime.now()));
        assertEquals(0, account.getPayPwdErrorCount());
    }

    @Test
    @DisplayName("锁定期间直接拒绝")
    void shouldRejectWhenLocked() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        account.setPayPwdLockTime(LocalDateTime.now().plusMinutes(30));
        when(accountMapper.selectOne(any())).thenReturn(account);

        BusinessException e = expectError(() -> payPasswordService.verify(MOBILE, PAY_PASSWORD));

        assertEquals(AccountErrorCode.E_130604, e.getErrorCode());
        verify(accountMapper, never()).updateById(any(Account.class));
    }

    @Test
    @DisplayName("修改需原密码正确")
    void shouldUpdateWithOldPassword() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);
        PayPasswordCmdDTO cmd = cmd("654321", "654321");
        cmd.setOldPassword(PAY_PASSWORD);

        payPasswordService.update(MOBILE, cmd);

        assertTrue(passwordEncoder.matches("654321", account.getPayPassword()));
    }

    @Test
    @DisplayName("修改时原密码错误按失败处理")
    void shouldRejectUpdateWhenOldPasswordWrong() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);
        PayPasswordCmdDTO cmd = cmd("654321", "654321");
        cmd.setOldPassword("000000");

        BusinessException e = expectError(() -> payPasswordService.update(MOBILE, cmd));

        assertEquals(AccountErrorCode.E_130603, e.getErrorCode());
        // 原密码错误按失败累计计数，但不得写入新密码
        assertEquals(1, account.getPayPwdErrorCount());
        assertTrue(passwordEncoder.matches(PAY_PASSWORD, account.getPayPassword()));
        assertTrue(!passwordEncoder.matches("654321", account.getPayPassword()));
    }

    @Test
    @DisplayName("找回时实名不匹配被拒绝")
    void shouldRejectResetWhenIdentityMismatch() {
        Account account = account(passwordEncoder.encode(PAY_PASSWORD), PasswordUtil.generate("Login@123"));
        when(accountMapper.selectOne(any())).thenReturn(account);
        ConsumerDTO profile = new ConsumerDTO();
        profile.setFullname("张三");
        profile.setIdNumber("110101199001010011");
        when(consumerProfileClient.getByMobile(MOBILE)).thenReturn(profile);

        PayPasswordResetDTO dto = new PayPasswordResetDTO();
        dto.setFullname("李四");
        dto.setIdNumber("110101199001010011");
        dto.setSmsKey("key");
        dto.setSmsCode("123456");
        dto.setPassword("654321");
        dto.setConfirmPassword("654321");

        BusinessException e = expectError(() -> payPasswordService.reset(MOBILE, dto));

        assertEquals(AccountErrorCode.E_130608, e.getErrorCode());
        verify(smsService, never()).verifySmsCode(any(), any());
    }

    @Test
    @DisplayName("找回成功并清空错误状态")
    void shouldResetSuccessAndClearState() {
        Account account = account(passwordEncoder.encode("000000"), PasswordUtil.generate("Login@123"));
        account.setPayPwdErrorCount(3);
        account.setPayPwdLockTime(LocalDateTime.now().plusMinutes(10));
        when(accountMapper.selectOne(any())).thenReturn(account);
        ConsumerDTO profile = new ConsumerDTO();
        profile.setFullname("张三");
        profile.setIdNumber("110101199001010011");
        when(consumerProfileClient.getByMobile(MOBILE)).thenReturn(profile);

        PayPasswordResetDTO dto = new PayPasswordResetDTO();
        dto.setFullname("张三");
        dto.setIdNumber("110101199001010011");
        dto.setSmsKey("key");
        dto.setSmsCode("123456");
        dto.setPassword("654321");
        dto.setConfirmPassword("654321");

        payPasswordService.reset(MOBILE, dto);

        assertTrue(passwordEncoder.matches("654321", account.getPayPassword()));
        assertEquals(0, account.getPayPwdErrorCount());
        assertNull(account.getPayPwdLockTime());
        verify(smsService).verifySmsCode("key", "123456");
        verify(accountMapper).update(any(), any());
    }
}

