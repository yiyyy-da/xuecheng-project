package com.xuecheng.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.mapper.XcRoleMapper;
import com.xuecheng.learning.mapper.XcUserMapper;
import com.xuecheng.learning.mapper.XcUserRoleMapper;
import com.xuecheng.learning.model.dto.AccountDto;
import com.xuecheng.learning.model.dto.QueryAccountParamsDto;
import com.xuecheng.learning.model.dto.UpdateAccountDto;
import com.xuecheng.learning.model.po.XcRole;
import com.xuecheng.learning.model.po.XcUser;
import com.xuecheng.learning.model.po.XcUserRole;
import com.xuecheng.learning.service.XcAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * @description 平台账号管理服务实现（仅超级管理员）
 * @author itcast
 */
@Slf4j
@Service
public class XcAccountServiceImpl implements XcAccountService {

    /**
     * 用户类型白名单：101001 学员 / 101002 机构端 / 101003 系统管理员
     */
    private static final List<String> UTYPE_WHITELIST = Arrays.asList("101001", "101002", "101003");

    private static final String SUPER_ROLE_CODE = "super";

    @Autowired
    XcUserMapper xcUserMapper;

    @Autowired
    XcRoleMapper xcRoleMapper;

    @Autowired
    XcUserRoleMapper xcUserRoleMapper;

    @Override
    public PageResult<AccountDto> pageList(QueryAccountParamsDto params, Long pageNo, Long pageSize) {
        Page<AccountDto> page = new Page<>(pageNo, pageSize);
        IPage<AccountDto> result = xcUserMapper.selectAccountPage(page,
                blankToNull(params != null ? params.getUsername() : null),
                blankToNull(params != null ? params.getName() : null));
        for (AccountDto account : result.getRecords()) {
            parseRoleTuples(account);
        }
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<XcRole> listRoles() {
        return xcRoleMapper.selectList(new QueryWrapper<XcRole>()
                .eq("status", "1")
                .orderByAsc("id"));
    }

    @Override
    public AccountDto getAccount(String userId) {
        XcUser user = xcUserMapper.selectById(userId);
        if (user == null) {
            XueChengPlusException.cast("账号不存在");
        }
        AccountDto account = new AccountDto();
        account.setUserId(user.getId());
        account.setUsername(user.getUsername());
        account.setName(user.getName());
        account.setCellphone(user.getCellphone());
        account.setEmail(user.getEmail());
        account.setCompanyId(user.getCompanyId());
        account.setUtype(user.getUtype());
        account.setStatus(user.getStatus());
        account.setCreateTime(user.getCreateTime());
        // 单查不走聚合 SQL，单独查角色填充
        List<XcUserRole> bindings = xcUserRoleMapper.selectList(
                new QueryWrapper<XcUserRole>().eq("user_id", userId));
        List<String> roleIds = new ArrayList<>();
        List<String> roleCodes = new ArrayList<>();
        List<String> roleNames = new ArrayList<>();
        for (XcUserRole binding : bindings) {
            XcRole role = xcRoleMapper.selectById(binding.getRoleId());
            if (role != null && "1".equals(role.getStatus())) {
                roleIds.add(role.getId());
                roleCodes.add(role.getRoleCode());
                roleNames.add(role.getRoleName());
            }
        }
        account.setRoleIds(roleIds);
        account.setRoleCodes(roleCodes);
        account.setRoleNames(roleNames);
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAccount(UpdateAccountDto dto, String currentUserId) {
        if (dto == null || StringUtils.isBlank(dto.getUserId())) {
            XueChengPlusException.cast("账号id不能为空");
        }
        // 禁止修改当前登录账号，防止超管把自己降级后锁定
        if (StringUtils.isNotBlank(currentUserId) && currentUserId.equals(dto.getUserId())) {
            XueChengPlusException.cast("不能修改当前登录账号");
        }
        XcUser user = xcUserMapper.selectById(dto.getUserId());
        if (user == null) {
            XueChengPlusException.cast("账号不存在");
        }
        if (StringUtils.isBlank(dto.getUtype()) || !UTYPE_WHITELIST.contains(dto.getUtype())) {
            XueChengPlusException.cast("用户类型不合法");
        }
        if (dto.getRoleIds() == null || dto.getRoleIds().isEmpty()) {
            XueChengPlusException.cast("请至少选择一个角色");
        }
        // 去重并校验角色合法
        List<String> roleIds = new ArrayList<>(new LinkedHashSet<>(dto.getRoleIds()));
        for (String roleId : roleIds) {
            XcRole role = xcRoleMapper.selectById(roleId);
            if (role == null || !"1".equals(role.getStatus())) {
                XueChengPlusException.cast("角色不存在或已停用");
            }
        }
        // 防止把最后一个持有 super 角色的账号降级，导致无人能进入账号管理
        boolean hadSuper = hasSuperRole(user.getId());
        boolean willHaveSuper = hasAnySuperRole(roleIds);
        if (hadSuper && !willHaveSuper && countSuperAccounts() <= 1) {
            XueChengPlusException.cast("该账号是最后一个超级管理员，不能移除其超级管理员角色");
        }

        XcUser updateUser = new XcUser();
        updateUser.setId(user.getId());
        updateUser.setUtype(dto.getUtype());
        xcUserMapper.updateById(updateUser);

        xcUserRoleMapper.delete(new QueryWrapper<XcUserRole>().eq("user_id", user.getId()));
        LocalDateTime now = LocalDateTime.now();
        for (String roleId : roleIds) {
            XcUserRole userRole = new XcUserRole();
            // xc_user_role.id 为 varchar(32) 主键，无自增，手动生成
            userRole.setId(IdWorker.get32UUID());
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            userRole.setCreateTime(now);
            userRole.setCreator(currentUserId);
            xcUserRoleMapper.insert(userRole);
        }
    }

    /**
     * @description 解析聚合 SQL 返回的 roleTuples（roleId|roleCode|roleName，逗号分隔）为三个列表
     */
    private void parseRoleTuples(AccountDto account) {
        List<String> roleIds = new ArrayList<>();
        List<String> roleCodes = new ArrayList<>();
        List<String> roleNames = new ArrayList<>();
        if (StringUtils.isNotBlank(account.getRoleTuples())) {
            for (String tuple : account.getRoleTuples().split(",")) {
                String[] parts = tuple.split("\\|", 3);
                if (parts.length == 3) {
                    roleIds.add(parts[0]);
                    roleCodes.add(parts[1]);
                    roleNames.add(parts[2]);
                }
            }
        }
        account.setRoleIds(roleIds);
        account.setRoleCodes(roleCodes);
        account.setRoleNames(roleNames);
        account.setRoleTuples(null);
    }

    private boolean hasSuperRole(String userId) {
        List<XcUserRole> bindings = xcUserRoleMapper.selectList(new QueryWrapper<XcUserRole>().eq("user_id", userId));
        return bindings.stream().anyMatch(this::isSuperBinding);
    }

    private boolean hasAnySuperRole(List<String> roleIds) {
        for (String roleId : roleIds) {
            XcRole role = xcRoleMapper.selectById(roleId);
            if (role != null && SUPER_ROLE_CODE.equals(role.getRoleCode())) {
                return true;
            }
        }
        return false;
    }

    private long countSuperAccounts() {
        XcRole superRole = xcRoleMapper.selectOne(new QueryWrapper<XcRole>().eq("role_code", SUPER_ROLE_CODE));
        if (superRole == null) {
            return 0;
        }
        return xcUserRoleMapper.selectCount(new QueryWrapper<XcUserRole>().eq("role_id", superRole.getId()));
    }

    private boolean isSuperBinding(XcUserRole binding) {
        XcRole role = xcRoleMapper.selectById(binding.getRoleId());
        return role != null && SUPER_ROLE_CODE.equals(role.getRoleCode());
    }

    private String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value;
    }

}
