package com.xuecheng.learning.model.dto;

import com.xuecheng.learning.model.po.XcComment;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @description 课程评价Dto(含回复列表)
 * @author itcast
 */
@Data
@ToString
public class CourseCommentDto extends XcComment {

    /**
     * 回复列表
     */
    private List<CommentReplyDto> replyDTOList;

}
