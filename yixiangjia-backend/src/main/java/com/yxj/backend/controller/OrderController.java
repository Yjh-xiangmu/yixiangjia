package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.dto.CreateOrderDTO;
import com.yxj.backend.entity.Order;
import com.yxj.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 提交订单并模拟支付
     */
    @PostMapping("/create")
    public Result<String> createOrder(@RequestBody CreateOrderDTO dto) {
        try {
            orderService.createOrder(dto);
            return Result.success("下单成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的订单列表
     */
    @GetMapping("/myOrders")
    public Result<List<Order>> getMyOrders(@RequestParam Integer userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        // 注意：数据库字段是 buyer_id，MyBatis-Plus 默认会自动转驼峰
        queryWrapper.eq("buyer_id", userId).orderByDesc("create_time");
        List<Order> list = orderService.list(queryWrapper);
        return Result.success(list);
    }
}