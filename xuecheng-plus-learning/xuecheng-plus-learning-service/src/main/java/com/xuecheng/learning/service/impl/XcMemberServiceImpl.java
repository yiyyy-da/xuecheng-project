package com.xuecheng.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.mapper.XcCompanyUserMapper;
import com.xuecheng.learning.mapper.XcUserMapper;
import com.xuecheng.learning.model.dto.MemberDto;
import com.xuecheng.learning.model.po.XcCompanyUser;
import com.xuecheng.learning.model.po.XcUser;
import com.xuecheng.learning.service.XcMemberService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description 机构成员管理服务实现
 * @author itcast
 */
@Slf4j
@Service
public class XcMemberServiceImpl implements XcMemberService {

    @Autowired
    XcCompanyUserMapper xcCompanyUserMapper;

    @Autowired
    XcUserMapper xcUserMapper;

    @Override
    public PageResult<MemberDto> pageList(String companyId, Long pageNo, Long pageSize) {
        Page<MemberDto> page = new Page<>(pageNo, pageSize);
        IPage<MemberDto> result = xcCompanyUserMapper.selectCompanyMembers(page, companyId);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public MemberDto findUserByPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            XueChengPlusException.cast("手机号不能为空");
        }
        XcUser user = xcUserMapper.selectOne(new QueryWrapper<XcUser>().eq("cellphone", phone));
        if (user == null) {
            XueChengPlusException.cast("用户不存在");
        }
        MemberDto memberDto = new MemberDto();
        memberDto.setUserId(user.getId());
        memberDto.setUsername(user.getUsername());
        memberDto.setName(user.getName());
        memberDto.setPhone(user.getCellphone());
        memberDto.setEmail(user.getEmail());
        memberDto.setSex(user.getSex());
        memberDto.setUserpic(user.getUserpic());
        // memberId/companyId 置 null，此时还未绑定
        return memberDto;
    }

    @Override
    public void bind(String companyId, String phone, String userId) {
        if (StringUtils.isBlank(phone) || StringUtils.isBlank(userId)) {
            XueChengPlusException.cast("手机号和用户不能为空");
        }
        // 校验手机号与用户匹配
        XcUser user = xcUserMapper.selectOne(new QueryWrapper<XcUser>().eq("cellphone", phone));
        if (user == null) {
            XueChengPlusException.cast("用户不存在");
        }
        if (!user.getId().equals(userId)) {
            XueChengPlusException.cast("手机号与用户不匹配");
        }
        // 一个用户只能属于一个机构
        List<XcCompanyUser> bindings = xcCompanyUserMapper.selectList(new QueryWrapper<XcCompanyUser>().eq("user_id", userId));
        if (!bindings.isEmpty()) {
            boolean bindSelf = bindings.stream().anyMatch(b -> companyId.equals(b.getCompanyId()));
            XueChengPlusException.cast(bindSelf ? "该用户已是本机构成员" : "该用户已绑定其他机构");
        }
        XcCompanyUser companyUser = new XcCompanyUser();
        // xc_company_user.id 为 varchar(32) 主键，无自增，手动生成
        companyUser.setId(IdWorker.get32UUID());
        companyUser.setCompanyId(companyId);
        companyUser.setUserId(userId);
        xcCompanyUserMapper.insert(companyUser);
    }

    @Override
    public void unbind(String companyId, String memberId) {
        XcCompanyUser companyUser = xcCompanyUserMapper.selectById(memberId);
        // 校验绑定记录属于本机构，防止路径变量越权删别家机构的绑定
        if (companyUser == null || !companyId.equals(companyUser.getCompanyId())) {
            XueChengPlusException.cast("记录不存在");
        }
        xcCompanyUserMapper.deleteById(memberId);
    }

}
