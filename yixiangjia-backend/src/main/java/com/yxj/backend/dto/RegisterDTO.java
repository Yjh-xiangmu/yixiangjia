package com.yxj.backend.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private Integer role; // 注册时的角色选择
}