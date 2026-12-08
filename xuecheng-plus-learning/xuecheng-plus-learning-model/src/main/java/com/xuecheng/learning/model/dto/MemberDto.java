package com.xuecheng.learning.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @description 机构成员 DTO，不含 password/salt 等敏感字段
 * @author itcast
 */
@Data
public class MemberDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成员id，即 xc_company_user.id，解绑用
     */
    private String memberId;

    /**
     * 用户id，即 xc_user.id
     */
    private String userId;

    private String companyId;

    private String username;

    /**
     * 称呼/昵称
     */
    private String name;

    /**
     * 手机号，对应 xc_user.cellphone
     */
    private String phone;

    private String email;

    /**
     * 性别 M/F
     */
    private String sex;

    /**
     * 用户照片
     */
    private String userpic;


}
