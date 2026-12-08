package com.xuecheng.learning.api;

import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.AddCourseCommentDto;
import com.xuecheng.learning.model.dto.CommentReplyDto;
import com.xuecheng.learning.model.dto.CourseCommentDto;
import com.xuecheng.learning.model.dto.QueryCourseCommentDto;
import com.xuecheng.learning.model.dto.ReplyCourseCommentDto;
import com.xuecheng.learning.service.CourseCommentService;
import com.xuecheng.learning.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description 课程评价接口
 * @author itcast
 */
@Api(value = "课程评价接口", tags = "课程评价接口")
@Slf4j
@RestController
@RequestMapping("/teaching")
public class CourseCommentController {

    @Autowired
    CourseCommentService courseCommentService;

    private SecurityUtil.XcUser getCurrentUser() {
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        if (user == null) {
            XueChengPlusException.cast("请先登录");
        }
        return user;
    }

    /**
     * @description 机构id只从 JWT 取，前端传入一律忽略
     */
    private Long getMyCompanyId() {
        SecurityUtil.XcUser user = getCurrentUser();
        if (StringUtils.isBlank(user.getCompanyId())) {
            XueChengPlusException.cast("当前账号未绑定机构");
        }
        return Long.valueOf(user.getCompanyId());
    }

    @ApiOperation("发表课程评价")
    @PostMapping("/course-comment")
    public CourseCommentDto addCourseComment(@RequestBody AddCourseCommentDto addCourseCommentDto) {
        SecurityUtil.XcUser user = getCurrentUser();
        return courseCommentService.addCourseComment(user.getId(), user.getName(), user.getNickname(), user.getUserpic(), addCourseCommentDto);
    }

    @ApiOperation("查询课程评价列表")
    @PostMapping("/course-comment/list")
    public PageResult<CourseCommentDto> queryCourseCommentPage(PageParams pageParams, @RequestBody QueryCourseCommentDto queryCourseCommentDto) {
        //body带targetId为公开视角(学员/门户),不带为机构视角(评价管理)
        Long companyId = queryCourseCommentDto == null || queryCourseCommentDto.getTargetId() == null
                ? getMyCompanyId() : null;
        return courseCommentService.queryCourseCommentPage(pageParams, queryCourseCommentDto, companyId);
    }

    @ApiOperation("回复课程评价")
    @PostMapping("/course-comment-reply")
    public CommentReplyDto replyCourseComment(@RequestBody ReplyCourseCommentDto replyCourseCommentDto) {
        SecurityUtil.XcUser user = getCurrentUser();
        return courseCommentService.replyCourseComment(user.getId(), user.getNickname(), getMyCompanyId(), replyCourseCommentDto);
    }

    @ApiOperation("删除本人的课程评价")
    @DeleteMapping("/course-comment/{commentId}")
    public void deleteCourseComment(@PathVariable("commentId") Long commentId) {
        SecurityUtil.XcUser user = getCurrentUser();
        courseCommentService.deleteCourseComment(user.getId(), commentId);
    }

    @ApiOperation("机构屏蔽/恢复课程评价")
    @PutMapping("/course-comment/hidden/{commentId}")
    public void toggleHidden(@PathVariable("commentId") Long commentId) {
        courseCommentService.toggleHidden(getMyCompanyId(), commentId);
    }

    @ApiOperation("查询当前用户对课程的已有评价")
    @GetMapping("/course-comment/my")
    public CourseCommentDto getMyCourseComment(@RequestParam("courseId") Long courseId) {
        SecurityUtil.XcUser user = getCurrentUser();
        return courseCommentService.getMyCourseComment(user.getId(), courseId);
    }

}
