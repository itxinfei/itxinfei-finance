package com.itxinfei.finance.consumer.controller;

import com.itxinfei.finance.api.consumer.model.BankCardBindDTO;
import com.itxinfei.finance.api.consumer.model.BankCardDTO;
import com.itxinfei.finance.api.consumer.model.CardVerifyResultDTO;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.service.BankCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 银行卡接口（FR-104）：绑卡、校验、按卡号查询、解绑。
 *
 * <p>C 端接口，不做 RBAC 权限码校验（RBAC 面向管理端），但所有操作都要求登录令牌，
 * 且数据范围限定为当前登录用户名下的卡片。
 */
@Slf4j
@Tag(name = "BankCard", description = "银行卡服务API")
@RestController
public class BankCardController {

    @Autowired
    private BankCardService bankCardService;

    @Operation(summary = "绑定银行卡")
    @Parameter(name = "bindDTO", description = "银行卡信息", required = true, in = ParameterIn.DEFAULT)
    @PostMapping("/bank-cards")
    public RestResponse<BankCardDTO> bind(@RequestBody BankCardBindDTO bindDTO) {
        return RestResponse.success(bankCardService.bind(bindDTO));
    }

    @Operation(summary = "校验银行卡（本地规则：卡号 Luhn + 预留手机号一致 + 实名）")
    @PostMapping("/bank-cards/q")
    public RestResponse<CardVerifyResultDTO> verify(@RequestBody BankCardBindDTO bindDTO) {
        return RestResponse.success(bankCardService.verify(bindDTO));
    }

    @Operation(summary = "按卡号查询本人银行卡（返回脱敏信息）")
    @Parameter(name = "cardNumber", description = "银行卡号", required = true, in = ParameterIn.PATH)
    @GetMapping("/bank-cards/card-number/{cardNumber}")
    public RestResponse<BankCardDTO> getByCardNumber(@PathVariable String cardNumber) {
        BankCardDTO bankCard = bankCardService.getMyCardByNumber(cardNumber);
        return bankCard == null ? RestResponse.validfail("该银行卡不存在") : RestResponse.success(bankCard);
    }

    @Operation(summary = "解绑银行卡（冻结资金不可解绑）")
    @Parameter(name = "id", description = "银行卡主键", required = true, in = ParameterIn.PATH)
    @DeleteMapping("/my/bank-cards/{id}")
    public RestResponse<Boolean> unbind(@PathVariable Long id) {
        bankCardService.unbind(id);
        return RestResponse.success(Boolean.TRUE);
    }
}
