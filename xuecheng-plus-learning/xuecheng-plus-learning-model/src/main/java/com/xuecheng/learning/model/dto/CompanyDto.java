package com.xuecheng.learning.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @description 机构资料 DTO，对应前端 ITeachingCompany 页面实际使用的字段
 * @author itcast
 */
@Data
public class CompanyDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 机构id，查询返回；保存时忽略，以后端 JWT 里的 companyId 为准
     */
    private String companyId;

    /**
     * 机构名称，唯一必填项
     */
    private String name;

    /**
     * 机构联系方式，对应 xc_company.mobile
     */
    private String phone;

    private String email;

    /**
     * 机构简介，对应 xc_company.intro
     */
    private String briefIntro;

    /**
     * 课程类目，对应 xc_company.worktype
     */
    private String mainCategory;

    private String logo;

    /**
     * 机构地址，xc_company 无对应列，查询返回 null，保存时丢弃
     */
    private String address;

    /**
     * 企业状态，仅查询返回，保存永不更新
     */
    private String status;


}
