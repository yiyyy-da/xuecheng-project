package com.xuecheng.content.service;

import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.content.model.dto.QueryCourseParamsDto;
import com.xuecheng.content.model.po.CourseBase;

/**
 * @description 课程审核管理(平台侧,超级管理员)
 */
public interface CourseAuditService {

    /**
     * @description 分页查询待审核课程列表(全平台,不区分机构)
     */
    PageResult<CourseBase> queryAuditList(PageParams pageParams, QueryCourseParamsDto queryCourseParamsDto);

    /**
     * @description 审核通过
     */
    void approve(Long courseId);

    /**
     * @description 审核不通过
     */
    void reject(Long courseId, String remark);
}
