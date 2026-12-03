package com.itxinfei.xfjr.consumer.agent;

import com.itxinfei.xfjr.api.consumer.model.ConsumerRequest;
import com.itxinfei.xfjr.api.depository.GatewayRequest;
import com.itxinfei.xfjr.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "xfjr-depository-agent")
public interface DepositoryAgentApiAgent {
    @PostMapping("/depository-agent/l/consumers")
    RestResponse<GatewayRequest> createConsumer(@RequestBody ConsumerRequest consumerRequest);
}
