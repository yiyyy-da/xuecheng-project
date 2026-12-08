package com.xuecheng.learning.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @description 角色信息，learning 库无此表，跨库映射 xcplus_users.xc_role
 * @author itcast
 */
@Data
@TableName("xcplus_users.xc_role")
public class XcRole implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String roleName;

    private String roleCode;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String status;

}
