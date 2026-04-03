package com.yxj.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.User;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    // 获取所有待审核的商家 (role = 1 且 status = 0)
    @GetMapping("/merchants/pending")
    public Result<List<User>> getPendingMerchants() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role", 1).eq("status", 0);
        List<User> list = userService.list(queryWrapper);
        return Result.success(list);
    }

    // 审核商家状态 (status: 1 审核通过, -1 审核拒绝)
    @PostMapping("/merchants/audit")
    public Result<Void> auditMerchant(@RequestParam Integer userId, @RequestParam Integer status) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setStatus(status);
        userService.updateById(user);
        return Result.success(null);
    }
}