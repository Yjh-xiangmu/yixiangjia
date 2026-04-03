package com.yxj.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yxj.backend.dto.LoginDTO;
import com.yxj.backend.dto.RegisterDTO;
import com.yxj.backend.entity.User;

public interface UserService extends IService<User> {
    User login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
}