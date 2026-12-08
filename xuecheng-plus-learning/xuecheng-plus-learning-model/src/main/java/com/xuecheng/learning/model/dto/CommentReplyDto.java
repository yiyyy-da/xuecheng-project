package com.xuecheng.learning.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @description 课程评价回复Dto
 * @author itcast
 */
@Data
public class CommentReplyDto {

    /**
     * 回复id
     */
    private Long replyId;

    /**
     * 评价id
     */
    private Long commentId;

    /**
     * 父回复id
     */
    private Long parentId;

    /**
     * 回复用户id
     */
    private String userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 回复内容
     */
    private String replyText;

    /**
     * 回复时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime replyDate;

    /**
     * 点赞数
     */
    private Integer praiseNum;

    /**
     * 1禁止回复 0允许
     */
    private Integer forbidReply;

}
