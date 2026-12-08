package com.xuecheng.ucenter.model.dto;

import lombok.Data;

/**
 * @description 注册请求参数
 */
@Data
public class RegisterDto {

    private String username;
    private String nickname;
    private String email;
    private String password;
    private String confirmpwd;
    private String checkcodekey;
    private String checkcode;
}
