package com.xuecheng.learning.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @description 机构与用户绑定关系，learning 库无此表，跨库映射 xcplus_users.xc_company_user，其 id 即前端 memberId
 * @author itcast
 */
@Data
@TableName("xcplus_users.xc_company_user")
public class XcCompanyUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String companyId;

    private String userId;


}
