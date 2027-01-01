package com.itxinfei.finance.depository.service;

import com.itxinfei.finance.depository.entity.Project;
import com.itxinfei.finance.depository.model.CreateProjectResponse;
import com.itxinfei.finance.depository.model.ModifyProjectResponse;
import com.baomidou.mybatisplus.spring.service.IService;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * <p>
 * 标的信息表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2019-05-13
 */
public interface ProjectService extends IService<Project> {

	/**
	 * 创建标的
	 * @param reqData 业务数据
	 * @return
	 */
	CreateProjectResponse createProject(String reqData);

	/**
	 * 更新标的状态
	 * @param reqData 业务数据
	 * @return
	 */
	ModifyProjectResponse modifyProject(String reqData);

	/**
	 * 根据标的编号获取标的信息
	 * @param projectNo
	 * @return
	 */
	Project getByProjectNo(String projectNo);

}
