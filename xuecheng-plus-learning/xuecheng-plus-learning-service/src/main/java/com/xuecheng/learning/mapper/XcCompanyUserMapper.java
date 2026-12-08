package com.xuecheng.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.learning.model.dto.MemberDto;
import com.xuecheng.learning.model.po.XcCompanyUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @description 机构成员绑定关系 Mapper，跨库操作 xcplus_users.xc_company_user
 * @author itcast
 */
public interface XcCompanyUserMapper extends BaseMapper<XcCompanyUser> {

    /**
     * 分页查询本机构成员，JOIN xc_user 带出用户信息
     */
    @Select("SELECT cu.id memberId, u.id userId, cu.company_id companyId, " +
            "u.username, u.name, u.cellphone phone, u.email, u.sex, u.userpic " +
            "FROM xcplus_users.xc_company_user cu " +
            "JOIN xcplus_users.xc_user u ON cu.user_id = u.id " +
            "WHERE cu.company_id = #{companyId}")
    IPage<MemberDto> selectCompanyMembers(Page<MemberDto> page, @Param("companyId") String companyId);

}
