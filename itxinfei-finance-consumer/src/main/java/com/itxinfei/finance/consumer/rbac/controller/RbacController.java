package com.itxinfei.finance.consumer.rbac.controller;

import com.itxinfei.finance.common.domain.BusinessException;
import com.itxinfei.finance.common.domain.RestResponse;
import com.itxinfei.finance.consumer.common.ConsumerErrorCode;
import com.itxinfei.finance.consumer.rbac.entity.Menu;
import com.itxinfei.finance.api.account.model.LoginUser;
import com.itxinfei.finance.consumer.audit.OperationAudit;
import com.itxinfei.finance.consumer.common.SecurityUtil;
import com.itxinfei.finance.consumer.rbac.model.AccountDTO;
import com.itxinfei.finance.consumer.rbac.model.PermCheckDTO;
import com.itxinfei.finance.consumer.rbac.model.RoleDTO;
import com.itxinfei.finance.consumer.rbac.security.AccountResolver;
import com.itxinfei.finance.consumer.rbac.security.RequirePrivilege;
import com.itxinfei.finance.consumer.rbac.service.RbacService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台 RBAC（FR-131）。/api/v1 管理接口。
 * 鉴权采用服务级权限校验（hasAuthority），等价于 @PreAuthorize 的授权判定；
 * 当服务启用 OAuth2 资源服务器后可无缝替换为 Spring Security 方法级注解。
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Rbac", description = "管理后台与RBAC API")
public class RbacController {

    @Autowired
    private RbacService rbacService;

    @Autowired
    private AccountResolver accountResolver;

    @Operation(summary = "当前用户菜单（按登录令牌解析账号，不接受前端传参）")
    @GetMapping("/my/menus")
    public RestResponse<List<Menu>> myMenus() {
        LoginUser user = SecurityUtil.getUser();
        Long accountId = accountResolver.resolveAccountId(user);
        if (accountId == null) {
            throw new BusinessException(ConsumerErrorCode.E_140502, "无法识别当前账号");
        }
        return RestResponse.success(rbacService.listMenusByAccount(accountId));
    }

    @Operation(summary = "角色列表")
    @RequirePrivilege("rbac:role:list")
    @GetMapping("/roles")
    public RestResponse<List<RoleDTO>> roles() {
        return RestResponse.success(rbacService.listRoles());
    }

    @Operation(summary = "创建角色")
    @RequirePrivilege("rbac:role:write")
    @OperationAudit(action = "创建角色", code = "rbac:role:write")
    @PostMapping("/roles")
    public RestResponse<RoleDTO> createRole(@RequestBody RoleDTO req) {
        return RestResponse.success(rbacService.createRole(req));
    }

    @Operation(summary = "更新角色")
    @RequirePrivilege("rbac:role:write")
    @OperationAudit(action = "更新角色", code = "rbac:role:write")
    @PutMapping("/roles/{id}")
    public RestResponse<RoleDTO> updateRole(@PathVariable("id") Long id, @RequestBody RoleDTO req) {
        return RestResponse.success(rbacService.updateRole(id, req));
    }

    @Operation(summary = "账号-角色列表")
    @RequirePrivilege("rbac:account:list")
    @GetMapping("/accounts")
    public RestResponse<List<AccountDTO>> accounts() {
        return RestResponse.success(rbacService.listAccounts());
    }

    @Operation(summary = "绑定账号-角色")
    @RequirePrivilege("rbac:account:bind")
    @OperationAudit(action = "绑定账号角色", code = "rbac:account:bind")
    @PostMapping("/accounts")
    public RestResponse<AccountDTO> createAccount(@RequestBody AccountDTO req) {
        return RestResponse.success(rbacService.createAccount(req));
    }

    @Operation(summary = "权限校验（无权限返回403，AC2）")
    @PostMapping("/perm/check")
    public RestResponse<Boolean> check(@RequestBody PermCheckDTO req) {
        if (!rbacService.hasAuthority(req.getAccountId(), req.getCode())) {
            throw new BusinessException(ConsumerErrorCode.E_140501, "无权限访问: " + req.getCode());
        }
        return RestResponse.success(true);
    }
}
