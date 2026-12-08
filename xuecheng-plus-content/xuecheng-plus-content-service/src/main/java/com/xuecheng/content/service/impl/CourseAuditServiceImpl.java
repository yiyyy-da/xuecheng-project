package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.content.mapper.CourseBaseMapper;
import com.xuecheng.content.mapper.CoursePublishPreMapper;
import com.xuecheng.content.model.dto.QueryCourseParamsDto;
import com.xuecheng.content.model.po.CourseBase;
import com.xuecheng.content.model.po.CoursePublishPre;
import com.xuecheng.content.service.CourseAuditService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description 课程审核管理实现(平台侧,超级管理员)
 */
@Service
@Slf4j
public class CourseAuditServiceImpl implements CourseAuditService {

    /**
     * 审核状态:审核中
     */
    private static final String AUDIT_STATUS_SUBMITTED = "202003";
    /**
     * 审核状态:审核通过
     */
    private static final String AUDIT_STATUS_PASSED = "202004";
    /**
     * 审核状态:审核不通过
     */
    private static final String AUDIT_STATUS_REJECTED = "202005";

    @Autowired
    CourseBaseMapper courseBaseMapper;

    @Autowired
    CoursePublishPreMapper coursePublishPreMapper;

    @Override
    public PageResult<CourseBase> queryAuditList(PageParams pageParams, QueryCourseParamsDto queryCourseParamsDto) {

        LambdaQueryWrapper<CourseBase> queryWrapper = new LambdaQueryWrapper<>();

        if (queryCourseParamsDto == null) {
            queryCourseParamsDto = new QueryCourseParamsDto();
        }

        //根据课程名称模糊查询
        queryWrapper.like(StringUtils.isNotEmpty(queryCourseParamsDto.getCourseName()),
                CourseBase::getName, queryCourseParamsDto.getCourseName());
        //根据课程发布状态查询
        queryWrapper.eq(StringUtils.isNotEmpty(queryCourseParamsDto.getPublishStatus()),
                CourseBase::getStatus, queryCourseParamsDto.getPublishStatus());
        //根据审核状态查询
        queryWrapper.eq(StringUtils.isNotEmpty(queryCourseParamsDto.getAuditStatus()),
                CourseBase::getAuditStatus, queryCourseParamsDto.getAuditStatus());
        //平台审核不区分机构,不按 companyId 过滤
        queryWrapper.orderByDesc(CourseBase::getCreateDate);

        Page<CourseBase> page = new Page<>(pageParams.getPageNo(), pageParams.getPageSize());
        Page<CourseBase> pageResult = courseBaseMapper.selectPage(page, queryWrapper);

        List<CourseBase> items = pageResult.getRecords();
        long total = pageResult.getTotal();

        return new PageResult<>(items, total, pageParams.getPageNo(), pageParams.getPageSize());
    }

    @Transactional
    @Override
    public void approve(Long courseId) {
        CoursePublishPre coursePublishPre = getAuditRecord(courseId);
        updateAuditStatus(coursePublishPre, AUDIT_STATUS_PASSED, null);
    }

    @Transactional
    @Override
    public void reject(Long courseId, String remark) {
        if (StringUtils.isBlank(remark)) {
            XueChengPlusException.cast("请填写审核意见");
        }
        CoursePublishPre coursePublishPre = getAuditRecord(courseId);
        updateAuditStatus(coursePublishPre, AUDIT_STATUS_REJECTED, remark);
    }

    private CoursePublishPre getAuditRecord(Long courseId) {
        if (courseId == null) {
            XueChengPlusException.cast("课程id为空");
        }
        CoursePublishPre coursePublishPre = coursePublishPreMapper.selectById(courseId);
        if (coursePublishPre == null) {
            XueChengPlusException.cast("该课程未提交审核,无审核记录");
        }
        if (!AUDIT_STATUS_SUBMITTED.equals(coursePublishPre.getStatus())) {
            XueChengPlusException.cast("课程不在审核中状态,禁止重复审核");
        }
        CourseBase courseBase = courseBaseMapper.selectById(courseId);
        if (courseBase == null) {
            XueChengPlusException.cast("课程不存在");
        }
        return coursePublishPre;
    }

    private void updateAuditStatus(CoursePublishPre coursePublishPre, String auditStatus, String remark) {
        LocalDateTime now = LocalDateTime.now();
        coursePublishPre.setStatus(auditStatus);
        coursePublishPre.setAuditDate(now);
        if (AUDIT_STATUS_REJECTED.equals(auditStatus)) {
            coursePublishPre.setRemark(remark);
        }
        coursePublishPreMapper.updateById(coursePublishPre);

        CourseBase courseBase = courseBaseMapper.selectById(coursePublishPre.getId());
        courseBase.setAuditStatus(auditStatus);
        courseBaseMapper.updateById(courseBase);
    }
}
