package com.xuecheng.learning.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description 修改账号身份的请求（用户类型 + 角色绑定）
 * @author itcast
 */
@Data
public class UpdateAccountDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;

    /**
     * 用户类型：101001 学员 / 101002 机构端 / 101003 系统管理员
     */
    private String utype;

    /**
     * 新的角色id列表
     */
    private List<String> roleIds;

}
