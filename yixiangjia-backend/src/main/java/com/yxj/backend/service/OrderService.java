package com.yxj.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yxj.backend.dto.CreateOrderDTO;
import com.yxj.backend.entity.Order;

public interface OrderService extends IService<Order> {
    /**
     * 创建订单（支持单件直接买和购物车批量结算）
     */
    void createOrder(CreateOrderDTO dto);
}