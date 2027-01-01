package com.itxinfei.finance.depository.service;



import com.itxinfei.finance.depository.common.constant.ProjectStatusCode;

import com.itxinfei.finance.depository.common.util.EncryptUtil;

import com.itxinfei.finance.depository.entity.Project;

import com.itxinfei.finance.depository.mapper.ProjectMapper;

import com.itxinfei.finance.depository.model.CreateProjectRequest;

import com.itxinfei.finance.depository.model.CreateProjectResponse;

import com.itxinfei.finance.depository.model.ModifyProjectRequest;

import com.itxinfei.finance.depository.model.ModifyProjectResponse;

import com.alibaba.fastjson2.JSON;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;

import org.springframework.stereotype.Service;



/**

 * <p>

 * 标的信息表 服务实现类

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2019-05-13

 */

@Slf4j

@Service

public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {



	@Override

	public CreateProjectResponse createProject(String reqData) {

		String decodeReqData = EncryptUtil.decodeUTF8StringBase64(reqData);

		CreateProjectRequest request = JSON.parseObject(decodeReqData, CreateProjectRequest.class);

		String requestNo = request.getRequestNo();



		//保存标的信息

		Project project = new Project();

		BeanUtils.copyProperties(request, project);

		project.setName(request.getProjectName());

		project.setDescription(request.getProjectDesc());

		project.setType(request.getProjectType());

		project.setPeriod(request.getProjectPeriod());

		project.setBorrowerAnnualRate(request.getAnnualRate());

		project.setAmount(request.getProjectAmount());

		project.setProjectStatus(ProjectStatusCode.RAISE.getCode());

		save(project);



		return new CreateProjectResponse(requestNo);

	}



	@Override

	public ModifyProjectResponse modifyProject(String reqData) {

		String decodeReqData = EncryptUtil.decodeUTF8StringBase64(reqData);

		ModifyProjectRequest request = JSON.parseObject(decodeReqData, ModifyProjectRequest.class);

		String requestNo = request.getRequestNo();



		update(Wrappers.<Project>update().lambda().eq(Project::getProjectNo, request.getProjectNo())

				.set(Project::getProjectStatus, request.getProjectStatus()));



		return new ModifyProjectResponse(requestNo);

	}



	@Override

	public Project getByProjectNo(String projectNo) {

		return getOne(Wrappers.<Project>query().lambda().eq(Project::getProjectNo, projectNo), false);

	}

}

