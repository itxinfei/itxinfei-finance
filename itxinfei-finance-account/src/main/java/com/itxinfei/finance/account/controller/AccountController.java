package com.itxinfei.finance.account.controller;


import com.itxinfei.finance.account.service.AccountFlowService;
import com.itxinfei.finance.account.service.AccountService;
import com.itxinfei.finance.account.service.FundService;
import com.itxinfei.finance.account.service.PayPasswordService;
import com.itxinfei.finance.api.AccountAPI;
import com.itxinfei.finance.api.account.model.AccountAssetDTO;
import com.itxinfei.finance.api.account.model.AccountDTO;
import com.itxinfei.finance.api.account.model.AccountFlowDTO;
import com.itxinfei.finance.api.account.model.AccountLoginDTO;
import com.itxinfei.finance.api.account.model.AccountRegisterDTO;
import com.itxinfei.finance.api.account.model.FundRecordDTO;
import com.itxinfei.finance.api.account.model.PayPasswordCmdDTO;
import com.itxinfei.finance.api.account.model.PayPasswordResetDTO;
import com.itxinfei.finance.api.account.model.RechargeCmdDTO;
import com.itxinfei.finance.api.account.model.WithdrawCmdDTO;
import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.CommonErrorCode;
import com.itxinfei.finance.common.domain.PageVO;
import com.itxinfei.finance.common.domain.RestResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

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

    @Autowired
    private PayPasswordService payPasswordService;

    @Autowired
    private FundService fundService;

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

    @Override
    @Operation(summary = "首次设置支付密码（FR-105）")
    @PostMapping("/my/pay-password")
    public RestResponse<Boolean> setPayPassword(@RequestBody PayPasswordCmdDTO cmd) {
        payPasswordService.set(currentMobile(), cmd);
        return RestResponse.success(true);
    }

    @Override
    @Operation(summary = "修改支付密码（FR-105）")
    @PutMapping("/my/pay-password")
    public RestResponse<Boolean> updatePayPassword(@RequestBody PayPasswordCmdDTO cmd) {
        payPasswordService.update(currentMobile(), cmd);
        return RestResponse.success(true);
    }

    @Override
    @Operation(summary = "校验支付密码（FR-105，连续错误锁定 1 小时）")
    @PostMapping("/my/pay-password/verify")
    public RestResponse<Boolean> verifyPayPassword(@RequestParam("password") String password) {
        payPasswordService.verify(currentMobile(), password);
        return RestResponse.success(true);
    }

    @Override
    @Operation(summary = "找回支付密码（FR-105，实名 + 短信验证码）")
    @PostMapping("/my/pay-password/reset")
    public RestResponse<Boolean> resetPayPassword(@RequestBody PayPasswordResetDTO dto) {
        payPasswordService.reset(currentMobile(), dto);
        return RestResponse.success(true);
    }

    @Override
    @Operation(summary = "充值（FR-107）")
    @PostMapping("/l/recharges")
    public RestResponse<FundRecordDTO> recharge(@RequestBody RechargeCmdDTO cmd) {
        return RestResponse.success(fundService.recharge(currentMobile(), cmd));
    }

    @Override
    @Operation(summary = "提现（FR-108）")
    @PostMapping("/l/withdraws")
    public RestResponse<FundRecordDTO> withdraw(@RequestBody WithdrawCmdDTO dto) {
        return RestResponse.success(fundService.withdraw(currentMobile(), dto));
    }

    /**
     * 从安全上下文的 JWT 取 mobile（与 AccountFlowServiceImpl 同口径）。
     */
    private String currentMobile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)
                || jwt.getClaimAsString("mobile") == null) {
            throw new BusinessException(CommonErrorCode.E_100106, "未获取到登录信息");
        }
        return jwt.getClaimAsString("mobile");
    }
}