package com.itxinfei.finance.transaction.agent;

import com.itxinfei.finance.api.consumer.model.BalanceDetailsDTO;
import com.itxinfei.finance.api.consumer.model.ConsumerDTO;
import com.itxinfei.finance.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
        C端服务代理
        */
@FeignClient(value = "itxinfei-finance-consumer")
public interface ConsumerApiAgent {
    @GetMapping("/consumer/l/currConsumer/{mobile}")
    RestResponse<ConsumerDTO> getCurrConsumer(@PathVariable("mobile") String mobile);

    @GetMapping("/consumer/l/balances/{userNo}")
    public RestResponse<BalanceDetailsDTO> getBalance(@PathVariable("userNo")
                                                              String userNo);
}
