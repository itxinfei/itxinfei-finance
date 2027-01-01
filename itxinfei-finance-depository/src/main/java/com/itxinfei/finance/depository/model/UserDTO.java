package com.itxinfei.finance.depository.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * <p>
 * 存管用户信息表
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-15
 */
@Data
@Schema(name = "UserDTO", description = "存管用户信息表")
public class UserDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "主键")
	private Long id;

	@Schema(description = "用户编码,生成唯一,用户在存管系统标识")
	private String userNo;

	@Schema(description = "真实姓名")
	private String fullname;

	@Schema(description = "身份证号")
	private String idNumber;

	@Schema(description = "存管支付密码")
	private String password;

	@Schema(description = "存管预留手机号")
	private String mobile;

	@Schema(description = "用户类型,个人or企业，预留")
	private Integer userType;

	@Schema(description = "用户角色")
	private String role;

	@Schema(description = "授权列表")
	private String authList;

	@Schema(description = "是否已绑定银行卡")
	private Integer isBindCard;

	@Schema(description = "应用编码")
	private String appCode;

	@Schema(description = "请求流水号")
	private String requestNo;

	@Schema(description = "产生时间")
	private LocalDateTime createDate;

}
