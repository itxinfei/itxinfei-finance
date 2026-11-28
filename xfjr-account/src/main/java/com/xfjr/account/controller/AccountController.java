package com.xfjr.account.controller;


import com.xfjr.account.service.AccountFlowService;
import com.xfjr.account.service.AccountService;
import com.xfjr.api.AccountAPI;
import com.xfjr.api.account.model.AccountAssetDTO;
import com.xfjr.api.account.model.AccountDTO;
import com.xfjr.api.account.model.AccountFlowDTO;
import com.xfjr.api.account.model.AccountLoginDTO;
import com.xfjr.api.account.model.AccountRegisterDTO;
import com.xfjr.common.domain.PageVO;
import com.xfjr.common.domain.RestResponse;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "统一账户服务的API")
public class AccountController implements AccountAPI {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountFlowService accountFlowService;

    @Operation(summary = "测试")
    @GetMapping("/hello")
    public String hello(){
        return "hello";
    }


    @Override
    @Operation(summary = "获取手机验证码")
    @Parameter(name = "mobile", description = "手机号", in = ParameterIn.PATH)
    @GetMapping("/sms/{mobile}")
    public RestResponse getSMSCode(@PathVariable String mobile) {
        return accountService.getSMSCode(mobile);
    }

    @Operation(summary = "校验手机号和验证码")
    @Parameters({
            @Parameter(name = "mobile", description = "手机号", required = true, in = ParameterIn.PATH),
            @Parameter(name = "key", description = "校验标识", required = true, in = ParameterIn.PATH),
            @Parameter(name = "code", description = "验证码", required = true, in = ParameterIn.PATH)})
    @Override
    @GetMapping("/mobiles/{mobile}/key/{key}/code/{code}")
    public RestResponse<Integer> checkMobile(@PathVariable String mobile,
                                             @PathVariable String key,
                                             @PathVariable String code) {
        return RestResponse.success(accountService.checkMobile(mobile,key,code));
    }

    @Override
    @Operation(summary = "用户注册")
    @PostMapping(value = "/l/accounts")
    public RestResponse<AccountDTO> register(@RequestBody AccountRegisterDTO accountRegisterDTO) {
        return  RestResponse.success(accountService.register(accountRegisterDTO));
    }

    @Operation(summary = "用户登录")
    @PostMapping(value = "/l/accounts/session")
    @Override
    public RestResponse<AccountDTO> login(@RequestBody AccountLoginDTO accountLoginDTO) {
        return RestResponse.success(accountService.login(accountLoginDTO));
    }

    @Override
    @Operation(summary = "我的资产总览（FR-106）")
    @GetMapping("/my/account")
    public RestResponse<AccountAssetDTO> getMyAccount() {
        AccountAssetDTO asset = accountFlowService.getMyAccount();
        if (asset == null) {
            return RestResponse.validfail("未找到当前用户账户");
        }
        return RestResponse.success(asset);
    }

    @Override
    @Operation(summary = "我的账变流水（FR-106，按类型与时间范围分页）")
    @GetMapping("/my/account/records")
    public RestResponse<PageVO<AccountFlowDTO>> getMyAccountRecords(
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return RestResponse.success(
                accountFlowService.getMyAccountRecords(bizType, start, end, pageNo, pageSize));
    }

    @Override
    @Operation(summary = "按手机号查询账号ID（内部）")
    @Parameter(name = "mobile", description = "手机号", in = ParameterIn.QUERY, required = true)
    @GetMapping("/l/accounts/by-mobile")
    public RestResponse<Long> getAccountIdByMobile(@RequestParam("mobile") String mobile) {
        return RestResponse.success(accountService.getAccountIdByMobile(mobile));
    }
}