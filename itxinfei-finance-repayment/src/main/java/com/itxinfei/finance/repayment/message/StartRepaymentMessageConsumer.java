package com.itxinfei.finance.repayment.message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



import com.itxinfei.finance.api.repayment.model.ProjectWithTendersDTO;

import com.itxinfei.finance.repayment.service.RepaymentService;

import com.alibaba.fastjson2.JSON;

import com.alibaba.fastjson2.JSONObject;

import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;

import org.apache.rocketmq.spring.core.RocketMQListener;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;



@Component

@RocketMQMessageListener(topic = "TP_START_REPAYMENT", consumerGroup = "CID_START_REPAYMENT")

public class StartRepaymentMessageConsumer implements RocketMQListener<String> {
    private static final Logger log = LoggerFactory.getLogger(StartRepaymentMessageConsumer.class);




    @Autowired

    private RepaymentService repaymentService;



    @Override

    public void onMessage(String msg) {

        log.info("消费消息：" + msg);

        //1.解析消息

        final JSONObject jsonObject = JSON.parseObject(msg);

        ProjectWithTendersDTO projectWithTendersDTO =

                JSONObject.parseObject(jsonObject.getString("projectWithTendersDTO"), ProjectWithTendersDTO.class);



        //2.调用业务层执行本地事务

        repaymentService.startRepayment(projectWithTendersDTO);

    }

}

