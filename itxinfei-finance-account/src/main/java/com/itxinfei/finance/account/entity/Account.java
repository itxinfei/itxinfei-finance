package com.itxinfei.finance.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;


@Data
@TableName("account")
public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId("ID")
    private Long id;

    /**
     * 用户名
     */
    @TableField("USERNAME")
    private String username;

    /**
     * 手机号
     */
    @TableField("MOBILE")
    private String mobile;

    /**
     * 密码
     */
    @TableField("PASSWORD")
    private String password;

    /**
     * 加密盐
     */
    @TableField("SALT")
    private String salt;

    /**
     * 账号状态
     */
    @TableField("STATUS")
    private Integer status;

    /**
     * 域(c：c端用户；b：b端用户)
     */
    @TableField("DOMAIN")
    private String domain;

    /**
     * 支付密码（BCrypt 散列，NULL 表示未设置）
     */
    @TableField("PAY_PASSWORD")
    private String payPassword;

    /**
     * 支付密码连续校验错误次数
     */
    @TableField("PAY_PWD_ERROR_COUNT")
    private Integer payPwdErrorCount;

    /**
     * 支付密码锁定截止时间，NULL 表示未锁定
     */
    @TableField("PAY_PWD_LOCK_TIME")
    private LocalDateTime payPwdLockTime;

}
