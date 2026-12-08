package com.xuecheng.learning.service;

import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.AddCourseCommentDto;
import com.xuecheng.learning.model.dto.CommentReplyDto;
import com.xuecheng.learning.model.dto.CourseCommentDto;
import com.xuecheng.learning.model.dto.QueryCourseCommentDto;
import com.xuecheng.learning.model.dto.ReplyCourseCommentDto;

/**
 * @description 课程评价业务接口
 * @author itcast
 */
public interface CourseCommentService {

    /**
     * @description 发表课程评价(每人每课一条,重复提交为覆盖更新),仅已选课且未过期的学员可评
     * @param userId 用户id
     * @param userName 用户名
     * @param nickName 用户昵称
     * @param userHead 用户头像
     * @param addCourseCommentDto 评价内容
     * @return com.xuecheng.learning.model.dto.CourseCommentDto
     */
    CourseCommentDto addCourseComment(String userId, String userName, String nickName, String userHead, AddCourseCommentDto addCourseCommentDto);

    /**
     * @description 分页查询课程评价,targetId有值为公开视角(该课程未屏蔽评价),否则机构视角(本机构全部评价)
     * @param pageParams 分页参数
     * @param queryCourseCommentDto 查询条件
     * @param companyId 机构id(机构视角必传)
     * @return com.xuecheng.base.model.PageResult<com.xuecheng.learning.model.dto.CourseCommentDto>
     */
    PageResult<CourseCommentDto> queryCourseCommentPage(PageParams pageParams, QueryCourseCommentDto queryCourseCommentDto, Long companyId);

    /**
     * @description 机构回复课程评价
     * @param userId 回复用户id
     * @param nickName 回复用户昵称
     * @param companyId 机构id
     * @param replyCourseCommentDto 回复内容
     * @return com.xuecheng.learning.model.dto.CommentReplyDto
     */
    CommentReplyDto replyCourseComment(String userId, String nickName, Long companyId, ReplyCourseCommentDto replyCourseCommentDto);

    /**
     * @description 删除本人课程评价(级联删除回复)
     * @param userId 用户id
     * @param commentId 评价id
     */
    void deleteCourseComment(String userId, Long commentId);

    /**
     * @description 机构屏蔽/恢复课程评价
     * @param companyId 机构id
     * @param commentId 评价id
     */
    void toggleHidden(Long companyId, Long commentId);

    /**
     * @description 查询当前用户对某课程的已有评价(可为null)
     * @param userId 用户id
     * @param courseId 课程id
     * @return com.xuecheng.learning.model.dto.CourseCommentDto
     */
    CourseCommentDto getMyCourseComment(String userId, Long courseId);

}
