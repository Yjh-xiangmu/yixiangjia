package com.yxj.backend.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxj.backend.dto.LoginDTO;
import com.yxj.backend.dto.RegisterDTO;
import com.yxj.backend.entity.User;
import com.yxj.backend.mapper.UserMapper;
import com.yxj.backend.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User login(LoginDTO loginDTO) {
        // 1. 将前端传来的密码进行MD5加密
        String encryptPassword = SecureUtil.md5(loginDTO.getPassword());

        // 2. 去数据库比对账号和加密后的密码
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername())
                .eq("password", encryptPassword);

        User user = this.getOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("账号或密码错误");
        }

        // 3. 拦截待审核的商家 (状态为 0)
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("您的商家资质正在审核中，请耐心等待");
        }

        return user;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        // 1. 检查账号是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", registerDTO.getUsername());
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("账号已存在");
        }

        // 2. 保存新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        // 密码MD5加密后存入数据库
        user.setPassword(SecureUtil.md5(registerDTO.getPassword()));
        user.setRole(registerDTO.getRole() != null ? registerDTO.getRole() : 0);
        user.setCreateTime(new Date());

        // 3. 设置审核状态和资质图片
        if (user.getRole() == 1) {
            user.setStatus(0); // 商家默认状态为 0 (待审核)
            user.setLicenseUrl(registerDTO.getLicenseUrl());
        } else {
            user.setStatus(1); // 普通用户或管理员默认状态为 1 (正常)
        }

        // 4. 调用 Mybatis-Plus 插入数据
        this.save(user);
    }
}