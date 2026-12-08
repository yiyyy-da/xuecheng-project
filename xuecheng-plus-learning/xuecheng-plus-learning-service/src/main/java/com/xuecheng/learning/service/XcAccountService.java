package com.xuecheng.learning.service;

import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.AccountDto;
import com.xuecheng.learning.model.dto.QueryAccountParamsDto;
import com.xuecheng.learning.model.dto.UpdateAccountDto;
import com.xuecheng.learning.model.po.XcRole;

import java.util.List;

/**
 * @description 平台账号管理服务（仅超级管理员）
 * @author itcast
 */
public interface XcAccountService {

    /**
     * @description 分页查询全平台账号，含角色信息
     */
    PageResult<AccountDto> pageList(QueryAccountParamsDto params, Long pageNo, Long pageSize);

    /**
     * @description 查询可用角色列表（编辑弹窗下拉）
     */
    List<XcRole> listRoles();

    /**
     * @description 按 id 查询账号（编辑弹窗回显）
     */
    AccountDto getAccount(String userId);

    /**
     * @description 修改账号身份：用户类型 + 角色绑定
     * @param currentUserId 当前登录用户id（Controller 从 JWT 取），用于禁止修改自己
     */
    void updateAccount(UpdateAccountDto dto, String currentUserId);

}
