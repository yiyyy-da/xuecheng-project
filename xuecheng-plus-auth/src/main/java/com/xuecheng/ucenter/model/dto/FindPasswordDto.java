package com.xuecheng.ucenter.model.dto;

import lombok.Data;

/**
 * @description 找回密码请求参数
 */
@Data
public class FindPasswordDto {

    private String email;
    private String password;
    private String confirmpwd;
    private String checkcodekey;
    private String checkcode;
}
