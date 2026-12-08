package com.xuecheng.learning.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @description 平台账号分页查询条件
 * @author itcast
 */
@Data
public class QueryAccountParamsDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名，模糊查询
     */
    private String username;

    /**
     * 姓名，模糊查询
     */
    private String name;

}
