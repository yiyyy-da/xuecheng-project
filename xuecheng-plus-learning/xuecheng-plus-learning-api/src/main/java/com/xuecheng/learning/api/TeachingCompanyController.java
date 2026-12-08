package com.xuecheng.learning.api;

import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.learning.model.dto.CompanyDto;
import com.xuecheng.learning.service.TeachingCompanyService;
import com.xuecheng.learning.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description 机构资料维护接口
 * @author itcast
 */
@Api(value = "机构资料维护接口", tags = "机构资料维护接口")
@Slf4j
@RestController
@RequestMapping("/teaching")
public class TeachingCompanyController {

    @Autowired
    TeachingCompanyService teachingCompanyService;

    /**
     * @description 机构id只从 JWT 取，前端传入一律忽略
     */
    private String getMyCompanyId() {
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        if (user == null || StringUtils.isBlank(user.getCompanyId())) {
            XueChengPlusException.cast("当前账号未绑定机构");
        }
        return user.getCompanyId();
    }

    @ApiOperation("查询本机构资料")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @GetMapping("/my-company")
    public CompanyDto getMyCompany() {
        return teachingCompanyService.getMyCompany(getMyCompanyId());
    }

    @ApiOperation("保存本机构资料")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @PutMapping("/company")
    public void updateCompany(@RequestBody CompanyDto companyDto) {
        teachingCompanyService.updateCompany(getMyCompanyId(), companyDto);
    }

}
