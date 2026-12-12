package com.itxinfei.finance.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 支付密码散列器（FR-105）。
 *
 * <p>登录密码沿用 {@code PasswordUtil}（MD5+salt，历史口径），支付密码按需求 AC4 使用 BCrypt。
 * 两者独立存储、互不换算；比较「不得与登录密码相同」时用 {@code PasswordUtil.verify} 反向校验明文。
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder payPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
