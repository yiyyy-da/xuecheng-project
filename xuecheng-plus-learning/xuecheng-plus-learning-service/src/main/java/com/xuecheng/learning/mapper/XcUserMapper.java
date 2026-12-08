package com.xuecheng.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.learning.model.dto.AccountDto;
import com.xuecheng.learning.model.po.XcUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @description 用户信息 Mapper，跨库操作 xcplus_users.xc_user
 * @author itcast
 */
public interface XcUserMapper extends BaseMapper<XcUser> {

    /**
     * 分页查询平台账号，LEFT JOIN 角色表聚合出每个账号的角色元组（roleId|roleCode|roleName，逗号分隔）
     * 搜索条件为空传 null，走全量
     */
    @Select("SELECT u.id userId, u.username, u.name, u.cellphone, u.email, u.company_id companyId, " +
            "u.utype, u.status, u.create_time createTime, " +
            "GROUP_CONCAT(CONCAT(r.id,'|',r.role_code,'|',r.role_name) SEPARATOR ',') roleTuples " +
            "FROM xcplus_users.xc_user u " +
            "LEFT JOIN xcplus_users.xc_user_role ur ON ur.user_id = u.id " +
            "LEFT JOIN xcplus_users.xc_role r ON r.id = ur.role_id AND r.status = '1' " +
            "WHERE (#{username} IS NULL OR u.username LIKE CONCAT('%',#{username},'%')) " +
            "AND (#{name} IS NULL OR u.name LIKE CONCAT('%',#{name},'%')) " +
            "GROUP BY u.id ORDER BY u.create_time DESC")
    IPage<AccountDto> selectAccountPage(Page<AccountDto> page,
                                        @Param("username") String username,
                                        @Param("name") String name);

}
