package com.xuecheng.learning.model.po;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 课程评价表
 * </p>
 *
 * @author itcast
 */
@Data
@TableName("xc_comment")
public class XcComment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "comment_id", type = IdType.AUTO)
    private Long commentId;

    /**
     * 课程id(course_publish.id)
     */
    private Long targetId;

    /**
     * 评价对象类型
     */
    private String targetType;

    /**
     * 课程名称,冗余CoursePublish.name
     */
    private String targetName;

    /**
     * 机构id
     */
    private Long companyId;

    /**
     * 用户id(xc_user.id为字符串)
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
     * 用户头像
     */
    private String userHead;

    /**
     * 评价内容
     */
    private String commentText;

    /**
     * 评分0-5
     */
    private Integer starRank;

    /**
     * 评价等级 1好评/0中评/-1差评
     */
    private Integer level;

    /**
     * 评价来源,同targetName
     */
    private String comeFrom;

    /**
     * 评价时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime commentDate;

    /**
     * 点赞数
     */
    private Integer praiseNum;

    /**
     * 1禁止回复 0允许
     */
    private Integer forbidReply;

    /**
     * 1机构屏蔽,公开列表不显示 0正常
     */
    private Integer hidden;


}
