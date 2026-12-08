package com.xuecheng.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.content.model.po.CoursePublish;
import com.xuecheng.learning.feignclient.ContentServiceClient;
import com.xuecheng.learning.mapper.XcCommentMapper;
import com.xuecheng.learning.mapper.XcCommentReplyMapper;
import com.xuecheng.learning.model.dto.AddCourseCommentDto;
import com.xuecheng.learning.model.dto.CommentReplyDto;
import com.xuecheng.learning.model.dto.CourseCommentDto;
import com.xuecheng.learning.model.dto.QueryCourseCommentDto;
import com.xuecheng.learning.model.dto.ReplyCourseCommentDto;
import com.xuecheng.learning.model.po.XcComment;
import com.xuecheng.learning.model.po.XcCommentReply;
import com.xuecheng.learning.service.CourseCommentService;
import com.xuecheng.learning.service.MyCourseTablesService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description 课程评价业务实现
 * @author itcast
 */
@Slf4j
@Service
public class CourseCommentServiceImpl implements CourseCommentService {

    /**
     * 评价等级:好评
     */
    private static final int LEVEL_GOOD = 1;
    /**
     * 评价等级:中评
     */
    private static final int LEVEL_MEDIUM = 0;
    /**
     * 评价等级:差评
     */
    private static final int LEVEL_BAD = -1;

    @Autowired
    XcCommentMapper xcCommentMapper;
    @Autowired
    XcCommentReplyMapper xcCommentReplyMapper;
    @Autowired
    ContentServiceClient contentServiceClient;
    @Autowired
    MyCourseTablesService myCourseTablesService;

    @Override
    public CourseCommentDto addCourseComment(String userId, String userName, String nickName, String userHead, AddCourseCommentDto addCourseCommentDto) {
        if (addCourseCommentDto == null || addCourseCommentDto.getCourseId() == null) {
            XueChengPlusException.cast("课程id不能为空");
        }
        if (StringUtils.isBlank(addCourseCommentDto.getCommentText())) {
            XueChengPlusException.cast("评价内容不能为空");
        }
        Integer starRank = addCourseCommentDto.getStarRank();
        if (starRank == null || starRank < 0 || starRank > 5) {
            XueChengPlusException.cast("评分须在0到5星之间");
        }
        Long courseId = addCourseCommentDto.getCourseId();
        //只有已选课且未过期的学员才能评价
        String learnStatus = myCourseTablesService.getLearningStatus(userId, courseId).getLearnStatus();
        if (!"702001".equals(learnStatus)) {
            XueChengPlusException.cast("只有已选课且未过期的学员才能评价");
        }
        //课程信息来自内容管理服务,fallback返回null必须判空
        CoursePublish coursePublish = contentServiceClient.getCoursepublish(courseId);
        if (coursePublish == null) {
            XueChengPlusException.cast("课程不存在或内容管理服务不可用");
        }
        XcComment xcComment = xcCommentMapper.selectOne(new LambdaQueryWrapper<XcComment>()
                .eq(XcComment::getUserId, userId)
                .eq(XcComment::getTargetId, courseId));
        boolean isNew = (xcComment == null);
        if (isNew) {
            xcComment = new XcComment();
            xcComment.setTargetId(courseId);
            xcComment.setTargetType("course");
            xcComment.setUserId(userId);
            xcComment.setUserName(userName);
            xcComment.setNickName(nickName);
            xcComment.setUserHead(userHead);
            xcComment.setPraiseNum(0);
            xcComment.setForbidReply(0);
            xcComment.setHidden(0);
        }
        xcComment.setTargetName(coursePublish.getName());
        xcComment.setComeFrom(coursePublish.getName());
        xcComment.setCompanyId(coursePublish.getCompanyId());
        xcComment.setCommentText(addCourseCommentDto.getCommentText());
        xcComment.setStarRank(starRank);
        xcComment.setLevel(calcLevel(starRank));
        xcComment.setCommentDate(LocalDateTime.now());
        if (isNew) {
            try {
                xcCommentMapper.insert(xcComment);
            } catch (DuplicateKeyException e) {
                //并发下唯一索引冲突,转为覆盖更新
                XcComment exist = xcCommentMapper.selectOne(new LambdaQueryWrapper<XcComment>()
                        .eq(XcComment::getUserId, userId)
                        .eq(XcComment::getTargetId, courseId));
                if (exist == null) {
                    XueChengPlusException.cast("发表评价失败,请稍后再试");
                }
                xcComment.setCommentId(exist.getCommentId());
                xcCommentMapper.updateById(xcComment);
            }
        } else {
            //覆盖更新,保留hidden/forbidReply及回复
            xcCommentMapper.updateById(xcComment);
        }
        return getCourseCommentDto(xcComment);
    }

    @Override
    public PageResult<CourseCommentDto> queryCourseCommentPage(PageParams pageParams, QueryCourseCommentDto queryCourseCommentDto, Long companyId) {
        long pageNo = pageParams.getPageNo();
        long pageSize = pageParams.getPageSize();
        QueryCourseCommentDto query = queryCourseCommentDto == null ? new QueryCourseCommentDto() : queryCourseCommentDto;
        LambdaQueryWrapper<XcComment> queryWrapper = new LambdaQueryWrapper<>();
        if (query.getTargetId() != null) {
            //公开视角:该课程未屏蔽的评价
            queryWrapper.eq(XcComment::getTargetId, query.getTargetId())
                    .eq(XcComment::getHidden, 0);
        } else {
            //机构视角:本机构全部评价(含已屏蔽,机构端可恢复)
            if (companyId == null) {
                XueChengPlusException.cast("当前账号未绑定机构");
            }
            queryWrapper.eq(XcComment::getCompanyId, companyId);
        }
        if (StringUtils.isNotBlank(query.getTargetName())) {
            queryWrapper.like(XcComment::getTargetName, query.getTargetName());
        }
        if (query.getLevel() != null) {
            queryWrapper.eq(XcComment::getLevel, query.getLevel());
        }
        queryWrapper.orderByDesc(XcComment::getCommentDate);
        Page<XcComment> page = xcCommentMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        List<CourseCommentDto> items = page.getRecords().stream()
                .map(this::getCourseCommentDto)
                .collect(Collectors.toList());
        assembleReplies(items);
        return new PageResult<>(items, page.getTotal(), pageNo, pageSize);
    }

    @Override
    public CommentReplyDto replyCourseComment(String userId, String nickName, Long companyId, ReplyCourseCommentDto replyCourseCommentDto) {
        if (replyCourseCommentDto == null || replyCourseCommentDto.getCommentId() == null) {
            XueChengPlusException.cast("评价id不能为空");
        }
        if (StringUtils.isBlank(replyCourseCommentDto.getReplyText())) {
            XueChengPlusException.cast("回复内容不能为空");
        }
        XcComment xcComment = xcCommentMapper.selectById(replyCourseCommentDto.getCommentId());
        if (xcComment == null) {
            XueChengPlusException.cast("评价不存在或已删除");
        }
        if (xcComment.getForbidReply() != null && xcComment.getForbidReply() == 1) {
            XueChengPlusException.cast("该评价已禁止回复");
        }
        if (companyId == null || !companyId.equals(xcComment.getCompanyId())) {
            XueChengPlusException.cast("只能回复本机构课程的评价");
        }
        XcCommentReply xcCommentReply = new XcCommentReply();
        xcCommentReply.setCommentId(xcComment.getCommentId());
        xcCommentReply.setUserId(userId);
        xcCommentReply.setNickName(nickName);
        xcCommentReply.setReplyText(replyCourseCommentDto.getReplyText());
        xcCommentReply.setReplyDate(LocalDateTime.now());
        xcCommentReply.setPraiseNum(0);
        xcCommentReply.setForbidReply(0);
        xcCommentReplyMapper.insert(xcCommentReply);
        CommentReplyDto commentReplyDto = new CommentReplyDto();
        BeanUtils.copyProperties(xcCommentReply, commentReplyDto);
        return commentReplyDto;
    }

    @Transactional
    @Override
    public void deleteCourseComment(String userId, Long commentId) {
        XcComment xcComment = xcCommentMapper.selectById(commentId);
        if (xcComment == null) {
            XueChengPlusException.cast("评价不存在或已删除");
        }
        if (!xcComment.getUserId().equals(userId)) {
            XueChengPlusException.cast("仅可删除本人的评价");
        }
        xcCommentReplyMapper.delete(new LambdaQueryWrapper<XcCommentReply>()
                .eq(XcCommentReply::getCommentId, commentId));
        xcCommentMapper.deleteById(commentId);
    }

    @Override
    public void toggleHidden(Long companyId, Long commentId) {
        XcComment xcComment = xcCommentMapper.selectById(commentId);
        if (xcComment == null) {
            XueChengPlusException.cast("评价不存在或已删除");
        }
        if (companyId == null || !companyId.equals(xcComment.getCompanyId())) {
            XueChengPlusException.cast("只能操作本机构课程的评价");
        }
        xcComment.setHidden(xcComment.getHidden() != null && xcComment.getHidden() == 1 ? 0 : 1);
        xcCommentMapper.updateById(xcComment);
    }

    @Override
    public CourseCommentDto getMyCourseComment(String userId, Long courseId) {
        XcComment xcComment = xcCommentMapper.selectOne(new LambdaQueryWrapper<XcComment>()
                .eq(XcComment::getUserId, userId)
                .eq(XcComment::getTargetId, courseId));
        if (xcComment == null) {
            return null;
        }
        CourseCommentDto courseCommentDto = getCourseCommentDto(xcComment);
        assembleReplies(Collections.singletonList(courseCommentDto));
        return courseCommentDto;
    }

    /**
     * @description po转Dto(不含回复列表)
     */
    private CourseCommentDto getCourseCommentDto(XcComment xcComment) {
        CourseCommentDto courseCommentDto = new CourseCommentDto();
        BeanUtils.copyProperties(xcComment, courseCommentDto);
        return courseCommentDto;
    }

    /**
     * @description 批量组装每条评价的回复列表
     */
    private void assembleReplies(List<CourseCommentDto> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        List<Long> commentIds = items.stream()
                .map(CourseCommentDto::getCommentId)
                .collect(Collectors.toList());
        List<XcCommentReply> replies = xcCommentReplyMapper.selectList(new LambdaQueryWrapper<XcCommentReply>()
                .in(XcCommentReply::getCommentId, commentIds)
                .orderByAsc(XcCommentReply::getReplyDate));
        Map<Long, List<CommentReplyDto>> repliesByCommentId = replies.stream()
                .map(reply -> {
                    CommentReplyDto replyDto = new CommentReplyDto();
                    BeanUtils.copyProperties(reply, replyDto);
                    return replyDto;
                })
                .collect(Collectors.groupingBy(CommentReplyDto::getCommentId));
        items.forEach(item -> item.setReplyDTOList(repliesByCommentId.getOrDefault(item.getCommentId(), Collections.emptyList())));
    }

    /**
     * @description 评分折算评价等级:4-5星好评,3星中评,0-2星差评
     */
    private int calcLevel(Integer starRank) {
        if (starRank >= 4) {
            return LEVEL_GOOD;
        }
        if (starRank == 3) {
            return LEVEL_MEDIUM;
        }
        return LEVEL_BAD;
    }

}
