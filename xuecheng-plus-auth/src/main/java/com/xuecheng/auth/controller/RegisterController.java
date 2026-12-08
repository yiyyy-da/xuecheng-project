package com.xuecheng.auth.controller;

import com.xuecheng.base.model.RestResponse;
import com.xuecheng.ucenter.model.dto.FindPasswordDto;
import com.xuecheng.ucenter.model.dto.RegisterDto;
import com.xuecheng.ucenter.service.RegisterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description 注册与找回密码
 */
@Slf4j
@Api(value = "注册与找回密码接口")
@RestController
public class RegisterController {

    @Autowired
    RegisterService registerService;

    @ApiOperation(value = "账号注册", notes = "邮箱验证码校验后注册")
    @PostMapping("/register")
    public RestResponse<Void> register(@RequestBody RegisterDto registerDto) {
        registerService.register(registerDto);
        return RestResponse.success();
    }

    @ApiOperation(value = "找回密码", notes = "邮箱验证码校验后重置密码")
    @PostMapping("/findpassword")
    public RestResponse<Void> findpassword(@RequestBody FindPasswordDto findPasswordDto) {
        registerService.findPassword(findPasswordDto);
        return RestResponse.success();
    }
}
