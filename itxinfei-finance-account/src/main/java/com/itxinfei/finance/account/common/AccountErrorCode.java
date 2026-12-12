
package com.itxinfei.finance.account.common;


import com.itxinfei.finance.common.domain.ErrorCode;

/**
 * 异常编码 0成功、-1熔断、 -2 标准参数校验不通过 -3会话超时
 * 前两位:服务标识
 * 中间两位:模块标识
 * 后两位:异常标识
 * 统一账号服务异常编码 以13开始
 */
public enum AccountErrorCode implements ErrorCode {

	E_130101(130101, "用户名已存在"),
	E_130104(130104, "用户未注册"),
	E_130105(130105, "用户名或密码错误"),
	E_140141(140141,"注册失败"),

	E_140151(140151,"获取短信验证码失败"),
	E_140152(140152,"验证码错误"),

	// 支付密码（FR-105）
	E_130601(130601, "未设置支付密码"),
	E_130602(130602, "支付密码已设置"),
	E_130603(130603, "支付密码错误"),
	E_130604(130604, "支付密码已锁定，请稍后再试"),
	E_130605(130605, "支付密码不得与登录密码相同"),
	E_130606(130606, "两次输入的支付密码不一致"),
	E_130607(130607, "原支付密码错误"),
	E_130608(130608, "实名信息不匹配"),
	E_130609(130609, "支付密码须为 6 位数字"),

	// 充值/提现（FR-107/108）
	E_130701(130701, "用户信息不存在"),
	E_130702(130702, "银行卡不存在或不属于当前用户"),
	E_130703(130703, "金额无效"),
	E_130704(130704, "超出单笔限额"),
	E_130705(130705, "可用余额不足"),
	E_130706(130706, "超出单日累计限额"),
	E_130707(130707, "用户状态异常，无法操作"),
	;

	private int code;
	private String desc;
		
	public int getCode() {
		return code;
	}

	public String getDesc() {
		return desc;
	}

	private AccountErrorCode(int code, String desc) {
		this.code = code;
		this.desc = desc;
	}


	public static AccountErrorCode setErrorCode(int code) {
       for (AccountErrorCode errorCode : AccountErrorCode.values()) {
           if (errorCode.getCode()==code) {
               return errorCode;
           }
       }
	       return null;
	}
}
