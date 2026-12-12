package com.itxinfei.finance.account.mq;

import com.itxinfei.finance.account.common.FundConstants;
import com.itxinfei.finance.account.service.FundNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 存管提现结果通知消费者（FR-108）。
 *
 * <p>topic {@code TP_GATEWAY_NOTIFY}，tag {@code WITHDRAW}；与充值共用处理逻辑，仅业务类型不同。
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "TP_GATEWAY_NOTIFY", selectorExpression = "WITHDRAW",
        consumerGroup = "itxinfei-finance-account-fund-withdraw")
public class WithdrawNotifyConsumer implements RocketMQListener<String> {

    @Autowired
    private FundNotifyService fundNotifyService;

    @Override
    public void onMessage(String message) {
        log.info("收到存管提现通知：{}", message);
        fundNotifyService.handle(FundConstants.BIZ_TYPE_WITHDRAW, message);
    }
}
