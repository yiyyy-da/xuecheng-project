package com.xuecheng.learning.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @description 平台账号信息（仅超级管理员的账号管理使用），不含 password/salt
 * @author itcast
 */
@Data
public class AccountDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;

    private String username;

    private String name;

    private String cellphone;

    private String email;

    private String companyId;

    /**
     * 用户类型：101001 学员 / 101002 机构端 / 101003 系统管理员
     */
    private String utype;

    private String status;

    private LocalDateTime createTime;

    /**
     * 聚合 SQL 的中间字段（roleId|roleCode|roleName，逗号分隔），仅 Mapper 接收用，不序列化到前端
     */
    @JsonIgnore
    private String roleTuples;

    /**
     * 角色id列表，编辑回显用
     */
    private List<String> roleIds;

    private List<String> roleCodes;

    private List<String> roleNames;

}
