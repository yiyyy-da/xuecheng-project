package com.xuecheng.learning.service;

import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.MemberDto;

/**
 * @description 机构成员管理服务
 * @author itcast
 */
public interface XcMemberService {

    /**
     * @description 分页查询机构成员
     * @param companyId 机构id，由 Controller 从 JWT 中解析
     */
    public PageResult<MemberDto> pageList(String companyId, Long pageNo, Long pageSize);

    /**
     * @description 根据手机号查询用户（绑定前查询用，未携带绑定信息）
     */
    public MemberDto findUserByPhone(String phone);

    /**
     * @description 绑定用户为机构成员
     * @param companyId 机构id，由 Controller 从 JWT 中解析
     */
    public void bind(String companyId, String phone, String userId);

    /**
     * @description 解绑机构成员，只删绑定关系行，不动 xc_user
     * @param companyId 机构id，由 Controller 从 JWT 中解析
     */
    public void unbind(String companyId, String memberId);

}
