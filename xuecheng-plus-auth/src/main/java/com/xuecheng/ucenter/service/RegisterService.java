package com.xuecheng.ucenter.service;

import com.xuecheng.ucenter.model.dto.FindPasswordDto;
import com.xuecheng.ucenter.model.dto.RegisterDto;

/**
 * @description 注册与找回密码
 */
public interface RegisterService {

    /**
     * @description 账号注册（邮箱验证码）
     * @param registerDto 注册参数
     */
    void register(RegisterDto registerDto);

    /**
     * @description 通过邮箱验证码重置密码
     * @param findPasswordDto 找回密码参数
     */
    void findPassword(FindPasswordDto findPasswordDto);
}
