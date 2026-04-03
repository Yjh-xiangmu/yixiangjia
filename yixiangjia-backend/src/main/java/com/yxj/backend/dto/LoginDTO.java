package com.yxj.backend.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String username;
    private String password;
    private String captcha; // 新增验证码字段
}