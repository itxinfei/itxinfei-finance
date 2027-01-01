package com.itxinfei.finance.depository.service;

import com.itxinfei.finance.depository.entity.BankUser;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 银行用户信息表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-13
 */
public interface BankUserService extends IService<BankUser> {

	/**
	 * 根据姓名和ID获取用户信息
	 * @param fullname 姓名
	 * @param idNumber 身份证号
	 * @return
	 */
	BankUser getUser(String fullname, String idNumber);

}
