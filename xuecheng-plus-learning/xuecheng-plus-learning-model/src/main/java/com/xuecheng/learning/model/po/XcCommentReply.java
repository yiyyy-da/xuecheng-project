package com.xuecheng.learning.model.po;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 课程评价回复表
 * </p>
 *
 * @author itcast
 */
@Data
@TableName("xc_comment_reply")
public class XcCommentReply implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "reply_id", type = IdType.AUTO)
    private Long replyId;

    /**
     * 评价id
     */
    private Long commentId;

    /**
     * 父回复id,可空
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
