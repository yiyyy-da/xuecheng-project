package com.xuecheng.ucenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.ucenter.feignclient.CheckCodeClient;
import com.xuecheng.ucenter.mapper.XcUserMapper;
import com.xuecheng.ucenter.model.dto.FindPasswordDto;
import com.xuecheng.ucenter.model.dto.RegisterDto;
import com.xuecheng.ucenter.model.po.XcUser;
import com.xuecheng.ucenter.service.RegisterService;
import com.alibaba.cloud.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * @description 注册与找回密码实现
 */
@Service
public class RegisterServiceImpl implements RegisterService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w-]+(\\.[\\w-]+)+$");

    @Autowired
    XcUserMapper xcUserMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    CheckCodeClient checkCodeClient;

    @Override
    public void register(RegisterDto registerDto) {
        if (registerDto == null
                || StringUtils.isBlank(registerDto.getUsername())
                || StringUtils.isBlank(registerDto.getEmail())
                || StringUtils.isBlank(registerDto.getPassword())) {
            throw new XueChengPlusException("账号、邮箱、密码不能为空");
        }
        if (!EMAIL_PATTERN.matcher(registerDto.getEmail()).matches()) {
            throw new XueChengPlusException("邮箱格式不正确");
        }
        if (!registerDto.getPassword().equals(registerDto.getConfirmpwd())) {
            throw new XueChengPlusException("两次输入的密码不一致");
        }
        verifyCheckcode(registerDto.getCheckcodekey(), registerDto.getCheckcode());

        String username = registerDto.getUsername();
        XcUser usernameExist = xcUserMapper.selectOne(new LambdaQueryWrapper<XcUser>().eq(XcUser::getUsername, username));
        if (usernameExist != null) {
            throw new XueChengPlusException("账号已存在");
        }
        XcUser emailExist = xcUserMapper.selectOne(new LambdaQueryWrapper<XcUser>().eq(XcUser::getEmail, registerDto.getEmail()));
        if (emailExist != null) {
            throw new XueChengPlusException("邮箱已注册");
        }

        XcUser xcUser = new XcUser();
        xcUser.setUsername(username);
        xcUser.setEmail(registerDto.getEmail());
        xcUser.setNickname(registerDto.getNickname());
        xcUser.setName(registerDto.getNickname());
        //BCrypt 自带随机盐，salt 字段留空；登录链路用 passwordEncoder.matches 校验该列
        xcUser.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        xcUser.setUtype("101001");
        xcUser.setStatus("1");
        xcUser.setCreateTime(LocalDateTime.now());
        xcUser.setUpdateTime(LocalDateTime.now());
        xcUserMapper.insert(xcUser);
    }

    @Override
    public void findPassword(FindPasswordDto findPasswordDto) {
        if (findPasswordDto == null
                || StringUtils.isBlank(findPasswordDto.getEmail())
                || StringUtils.isBlank(findPasswordDto.getPassword())) {
            throw new XueChengPlusException("邮箱、密码不能为空");
        }
        if (!EMAIL_PATTERN.matcher(findPasswordDto.getEmail()).matches()) {
            throw new XueChengPlusException("邮箱格式不正确");
        }
        if (!findPasswordDto.getPassword().equals(findPasswordDto.getConfirmpwd())) {
            throw new XueChengPlusException("两次输入的密码不一致");
        }
        verifyCheckcode(findPasswordDto.getCheckcodekey(), findPasswordDto.getCheckcode());

        XcUser xcUser = xcUserMapper.selectOne(new LambdaQueryWrapper<XcUser>().eq(XcUser::getEmail, findPasswordDto.getEmail()));
        if (xcUser == null) {
            throw new XueChengPlusException("该邮箱未注册");
        }
        XcUser update = new XcUser();
        update.setId(xcUser.getId());
        update.setPassword(passwordEncoder.encode(findPasswordDto.getPassword()));
        update.setUpdateTime(LocalDateTime.now());
        xcUserMapper.updateById(update);
    }

    private void verifyCheckcode(String checkcodekey, String checkcode) {
        if (StringUtils.isBlank(checkcodekey) || StringUtils.isBlank(checkcode)) {
            throw new XueChengPlusException("验证码为空");
        }
        Boolean verify = checkCodeClient.verify(checkcodekey, checkcode);
        if (!Boolean.TRUE.equals(verify)) {
            throw new XueChengPlusException("验证码输入错误");
        }
    }
}
