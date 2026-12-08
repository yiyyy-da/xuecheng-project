package com.xuecheng.content.api;

import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.content.model.dto.QueryCourseParamsDto;
import com.xuecheng.content.model.po.CourseBase;
import com.xuecheng.content.service.CourseAuditService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @description 课程审核管理(平台侧,仅超级管理员)
 */
@Api(value = "课程审核管理接口", tags = "课程审核管理接口")
@RestController
public class CourseAuditController {

    @Autowired
    CourseAuditService courseAuditService;

    @ApiOperation("审核课程查询接口")
    @PreAuthorize("hasAnyAuthority('xc_superadmin')")
    @PostMapping("/courseaudit/list")
    public PageResult<CourseBase> list(PageParams pageParams, @RequestBody(required = false) QueryCourseParamsDto queryCourseParams) {
        return courseAuditService.queryAuditList(pageParams, queryCourseParams);
    }

    @ApiOperation("审核通过")
    @PreAuthorize("hasAnyAuthority('xc_superadmin')")
    @PostMapping("/courseaudit/approve/{courseId}")
    public void approve(@PathVariable("courseId") Long courseId) {
        courseAuditService.approve(courseId);
    }

    @ApiOperation("审核不通过")
    @PreAuthorize("hasAnyAuthority('xc_superadmin')")
    @PostMapping("/courseaudit/reject/{courseId}")
    public void reject(@PathVariable("courseId") Long courseId, @RequestParam("remark") String remark) {
        courseAuditService.reject(courseId, remark);
    }
}
