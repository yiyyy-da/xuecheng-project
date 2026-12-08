package com.xuecheng.learning.service.impl;

import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.learning.mapper.XcCompanyMapper;
import com.xuecheng.learning.model.dto.CompanyDto;
import com.xuecheng.learning.model.po.XcCompany;
import com.xuecheng.learning.service.TeachingCompanyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description 机构资料维护服务实现
 * @author itcast
 */
@Slf4j
@Service
public class TeachingCompanyServiceImpl implements TeachingCompanyService {

    @Autowired
    XcCompanyMapper xcCompanyMapper;

    @Override
    public CompanyDto getMyCompany(String companyId) {
        XcCompany company = xcCompanyMapper.selectById(companyId);
        if (company == null) {
            XueChengPlusException.cast("机构不存在");
        }
        CompanyDto companyDto = new CompanyDto();
        companyDto.setCompanyId(company.getId());
        companyDto.setName(company.getName());
        companyDto.setPhone(company.getMobile());
        companyDto.setEmail(company.getEmail());
        companyDto.setBriefIntro(company.getIntro());
        companyDto.setMainCategory(company.getWorktype());
        companyDto.setLogo(company.getLogo());
        companyDto.setStatus(company.getStatus());
        // address 无对应表列，保持 null；linkname/identitypic/businesspic 等审核类列不进 DTO
        return companyDto;
    }

    @Override
    public void updateCompany(String companyId, CompanyDto companyDto) {
        if (StringUtils.isBlank(companyDto.getName())) {
            XueChengPlusException.cast("机构名称不能为空");
        }
        XcCompany existCompany = xcCompanyMapper.selectById(companyId);
        if (existCompany == null) {
            XueChengPlusException.cast("机构不存在");
        }
        // 只组装允许修改的列，updateById 跳过 null 字段，天然不触碰 status/identitypic/businesspic/linkname 等审核列；
        // 忽略 DTO 中的 companyId/address/title/verifyCode/verifyKey
        XcCompany company = new XcCompany();
        company.setId(companyId);
        company.setName(companyDto.getName());
        company.setMobile(companyDto.getPhone());
        company.setEmail(companyDto.getEmail());
        company.setIntro(companyDto.getBriefIntro());
        company.setWorktype(companyDto.getMainCategory());
        company.setLogo(companyDto.getLogo());
        xcCompanyMapper.updateById(company);
    }

}
