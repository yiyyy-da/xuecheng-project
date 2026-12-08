package com.xuecheng.learning.model.dto;

import lombok.Data;

/**
 * @description 课程评价查询Dto
 * @author itcast
 */
@Data
public class QueryCourseCommentDto {

    /**
     * 课程id(传入则按公开视角查询该课程未屏蔽评价;不传则按机构视角查询本机构全部评价)
     */
    private Long targetId;

    /**
     * 课程名称模糊查询(机构视角)
     */
    private String targetName;

    /**
     * 评价等级 1好评/0中评/-1差评
     */
    private Integer level;

}
