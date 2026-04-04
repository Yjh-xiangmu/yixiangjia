package com.yxj.backend.controller;

import com.yxj.backend.common.Result;
import com.yxj.backend.entity.User;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 真实更新用户个人信息（地址、偏好等）
    @PostMapping("/update")
    public Result<User> updateUserInfo(@RequestBody User user) {
        try {
            // 更新数据库
            userService.updateById(user);
            // 将更新后的最新数据返回给前端，用于刷新本地缓存
            User updatedUser = userService.getById(user.getId());
            return Result.success(updatedUser);
        } catch (Exception e) {
            return Result.error("信息保存失败");
        }
    }
}