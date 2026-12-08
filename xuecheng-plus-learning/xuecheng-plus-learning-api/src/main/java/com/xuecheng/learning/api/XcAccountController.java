package com.xuecheng.learning.api;

import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.AccountDto;
import com.xuecheng.learning.model.dto.QueryAccountParamsDto;
import com.xuecheng.learning.model.dto.UpdateAccountDto;
import com.xuecheng.learning.model.po.XcRole;
import com.xuecheng.learning.service.XcAccountService;
import com.xuecheng.learning.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @description 平台账号管理接口（仅超级管理员）
 * 本服务 context-path 为 /learning（Nacos 配置），网关转发 /learning/xc-account/**，
 * context-path 消费掉 /learning 后实际映射为 /xc-account
 * @author itcast
 */
@Api(value = "平台账号管理接口", tags = "平台账号管理接口")
@Slf4j
@RestController
@RequestMapping("/xc-account")
public class XcAccountController {

    @Autowired
    XcAccountService xcAccountService;

    @ApiOperation("平台账号分页查询")
    @PreAuthorize("hasAuthority('xc_superadmin')")
    @PostMapping("/list")
    public PageResult<AccountDto> list(@RequestParam(value = "pageNo", defaultValue = "1") Long pageNo,
                                       @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize,
                                       @RequestBody(required = false) QueryAccountParamsDto params) {
        return xcAccountService.pageList(params, pageNo, pageSize);
    }

    @ApiOperation("可用角色列表")
    @PreAuthorize("hasAuthority('xc_superadmin')")
    @GetMapping("/roles")
    public List<XcRole> roles() {
        return xcAccountService.listRoles();
    }

    @ApiOperation("按id查询账号")
    @PreAuthorize("hasAuthority('xc_superadmin')")
    @GetMapping("/{userId}")
    public AccountDto get(@PathVariable("userId") String userId) {
        return xcAccountService.getAccount(userId);
    }

    @ApiOperation("修改账号身份（用户类型+角色）")
    @PreAuthorize("hasAuthority('xc_superadmin')")
    @PostMapping("/update")
    public void update(@RequestBody UpdateAccountDto dto) {
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        xcAccountService.updateAccount(dto, user != null ? user.getId() : null);
    }

}
