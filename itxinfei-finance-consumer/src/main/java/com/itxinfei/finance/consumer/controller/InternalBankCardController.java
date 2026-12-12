package com.itxinfei.finance.consumer.controller;

import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.service.BankCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内部银行卡查询（供账户域资金操作校验卡的归属与状态，FR-107/108）。
 *
 * <p>路径在 {@code /l/**} 放行范围内，属于服务间内部调用，不携带用户令牌；
 * 仅按 consumerId 维度查询，不暴露跨用户能力。
 */
@Slf4j
@Tag(name = "InternalBankCard", description = "内部银行卡查询API")
@RestController
public class InternalBankCardController {

    @Autowired
    private BankCardService bankCardService;

    @Operation(summary = "按用户标识查询银行卡（内部，明文返回）")
    @Parameter(name = "consumerId", description = "用户标识", required = true, in = ParameterIn.PATH)
    @GetMapping("/l/bank-cards/by-consumer/{consumerId}")
    public RestResponse<List<BankCardDTO>> getByConsumerId(@PathVariable Long consumerId) {
        return RestResponse.success(bankCardService.listByConsumerId(consumerId));
    }
}
