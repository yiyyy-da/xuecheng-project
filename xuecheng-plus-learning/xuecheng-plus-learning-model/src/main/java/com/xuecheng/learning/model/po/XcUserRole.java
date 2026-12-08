package com.xuecheng.learning.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @description 用户角色绑定关系，learning 库无此表，跨库映射 xcplus_users.xc_user_role
 * @author itcast
 */
@Data
@TableName("xcplus_users.xc_user_role")
public class XcUserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String userId;

    private String roleId;

    private LocalDateTime createTime;

    private String creator;

}
