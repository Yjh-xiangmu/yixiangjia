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

    // 查询用户信息（用于收货后刷新积分等）
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestParam Integer id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null); // 不返回密码
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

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