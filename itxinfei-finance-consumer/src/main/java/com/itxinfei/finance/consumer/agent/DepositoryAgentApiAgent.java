package com.itxinfei.finance.consumer.agent;

import com.itxinfei.finance.api.consumer.model.ConsumerRequest;
import com.itxinfei.finance.api.depository.GatewayRequest;
import com.itxinfei.finance.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "itxinfei-finance-depository-agent")
public interface DepositoryAgentApiAgent {
    @PostMapping("/depository-agent/l/consumers")
    RestResponse<GatewayRequest> createConsumer(@RequestBody ConsumerRequest consumerRequest);
}
