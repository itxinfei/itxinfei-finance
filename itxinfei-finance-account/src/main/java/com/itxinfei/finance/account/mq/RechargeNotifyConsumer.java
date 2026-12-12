package com.itxinfei.finance.account.mq;

import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.service.FundNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 存管充值结果通知消费者（FR-107）。
 *
 * <p>topic {@code TP_GATEWAY_NOTIFY}，tag {@code RECHARGE}；消费失败由 RocketMQ 重投，
 * 业务侧按请求流水号幂等，重复投递不会重复入账。
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "TP_GATEWAY_NOTIFY", selectorExpression = "RECHARGE",
        consumerGroup = "itxinfei-finance-account-fund-recharge")
public class RechargeNotifyConsumer implements RocketMQListener<String> {

    @Autowired
    private FundNotifyService fundNotifyService;

    @Override
    public void onMessage(String message) {
        log.info("收到存管充值通知：{}", message);
        fundNotifyService.handle(FundConstants.BIZ_TYPE_RECHARGE, message);
    }
}
