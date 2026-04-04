package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.dto.CreateOrderDTO;
import com.yxj.backend.entity.Order;
import com.yxj.backend.entity.Product;
import com.yxj.backend.entity.User;
import com.yxj.backend.service.OrderService;
import com.yxj.backend.service.ProductService;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @PostMapping("/create")
    public Result<String> createOrder(@RequestBody CreateOrderDTO dto) {
        try {
            orderService.createOrder(dto);
            return Result.success("下单成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 查买家的订单（附带卖家名和商品信息）
    @GetMapping("/myOrders")
    public Result<List<Order>> getMyOrders(@RequestParam Integer userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_id", userId).orderByDesc("create_time");
        List<Order> orders = orderService.list(queryWrapper);
        for (Order order : orders) {
            User seller = userService.getById(order.getSellerId());
            order.setSellerName(seller != null ? seller.getUsername() : "未知卖家");
            Product product = productService.getById(order.getProductId());
            if (product != null) order.setProductInfo(product.getCategory() + " - " + product.getBrand());
        }
        return Result.success(orders);
    }

    // 查卖家/发布者的订单（附带买家名和商品信息）
    @GetMapping("/mySales")
    public Result<List<Order>> getMySales(@RequestParam Integer userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seller_id", userId).orderByDesc("create_time");
        List<Order> orders = orderService.list(queryWrapper);
        for (Order order : orders) {
            User buyer = userService.getById(order.getBuyerId());
            order.setBuyerName(buyer != null ? buyer.getUsername() : "未知买家");
            Product product = productService.getById(order.getProductId());
            if (product != null) order.setProductInfo(product.getCategory() + " - " + product.getBrand());
        }
        return Result.success(orders);
    }

    // 卖家/捐赠者确认订单（status: 0 → 1），用于捐赠单被认领后确认发货意愿
    @GetMapping("/confirm")
    public Result<String> confirmOrder(@RequestParam Integer orderId) {
        Order order = orderService.getById(orderId);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1);
            orderService.updateById(order);
            return Result.success("已确认，请尽快安排发货");
        }
        return Result.error("订单状态异常，无法确认");
    }

    // 卖家发货，支持填入物流单号
    @GetMapping("/ship")
    public Result<String> shipOrder(@RequestParam Integer orderId,
                                    @RequestParam(required = false) String logisticsNo) {
        Order order = orderService.getById(orderId);
        if (order != null && order.getStatus() == 1) {
            order.setStatus(2);
            if (logisticsNo != null && !logisticsNo.trim().isEmpty()) {
                order.setLogisticsNo(logisticsNo.trim());
            }
            orderService.updateById(order);
            return Result.success("发货成功");
        }
        return Result.error("订单状态异常，无法发货");
    }

    // 买家/认领方确认收货，并结算积分
    @GetMapping("/receive")
    public Result<String> receiveOrder(@RequestParam Integer orderId) {
        Order order = orderService.getById(orderId);
        if (order != null && order.getStatus() == 2) {
            order.setStatus(3);
            orderService.updateById(order);

            // 交易完成：买家+10积分，卖家+20积分
            User buyer = userService.getById(order.getBuyerId());
            if (buyer != null) {
                buyer.setPoints((buyer.getPoints() == null ? 0 : buyer.getPoints()) + 10);
                userService.updateById(buyer);
            }
            User seller = userService.getById(order.getSellerId());
            if (seller != null) {
                seller.setPoints((seller.getPoints() == null ? 0 : seller.getPoints()) + 20);
                userService.updateById(seller);
            }
            return Result.success("收货成功，积分已到账");
        }
        return Result.error("订单状态异常，无法收货");
    }
}
