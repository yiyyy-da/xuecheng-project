package com.xuecheng.learning.model.dto;

import lombok.Data;

/**
 * @description 发表课程评价请求Dto
 * @author itcast
 */
@Data
public class AddCourseCommentDto {

    /**
     * 课程id
     */
    private Long courseId;

    /**
     * 评价内容
     */
    private String commentText;

    /**
     * 评分0-5
     */
    private Integer starRank;

}
