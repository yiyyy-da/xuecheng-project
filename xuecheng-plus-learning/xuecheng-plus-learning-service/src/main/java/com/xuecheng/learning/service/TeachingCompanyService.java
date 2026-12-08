package com.xuecheng.learning.service;

import com.xuecheng.learning.model.dto.CompanyDto;

/**
 * @description 机构资料维护服务
 * @author itcast
 */
public interface TeachingCompanyService {

    /**
     * @description 查询机构资料
     * @param companyId 机构id，由 Controller 从 JWT 中解析
     */
    public CompanyDto getMyCompany(String companyId);

    /**
     * @description 保存机构资料（只更新允许修改的列，不触碰审核类列）
     * @param companyId 机构id，由 Controller 从 JWT 中解析，忽略 DTO 里的值以防越权
     */
    public void updateCompany(String companyId, CompanyDto companyDto);

}
