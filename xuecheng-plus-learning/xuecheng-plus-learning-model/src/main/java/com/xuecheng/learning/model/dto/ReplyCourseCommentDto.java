package com.xuecheng.learning.model.dto;

import lombok.Data;

/**
 * @description 回复课程评价请求Dto
 * @author itcast
 */
@Data
public class ReplyCourseCommentDto {

    /**
     * 评价id
     */
    private Long commentId;

    /**
     * 回复内容
     */
    private String replyText;

}
