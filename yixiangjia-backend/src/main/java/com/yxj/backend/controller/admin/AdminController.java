package com.yxj.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Order;
import com.yxj.backend.entity.Product;
import com.yxj.backend.entity.Refund;
import com.yxj.backend.entity.User;
import com.yxj.backend.mapper.OrderMapper;
import com.yxj.backend.mapper.RefundMapper;
import com.yxj.backend.service.OrderService;
import com.yxj.backend.service.ProductService;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private ProductService productService;
    @Autowired private OrderService orderService;
    @Autowired private OrderMapper orderMapper;
    @Autowired private RefundMapper refundMapper;

    // ===== 商家资质审核 =====

    @GetMapping("/merchants/pending")
    public Result<List<User>> getPendingMerchants() {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("role", 1).eq("status", 0);
        return Result.success(userService.list(qw));
    }

    @PostMapping("/merchants/audit")
    public Result<Void> auditMerchant(@RequestParam Integer userId, @RequestParam Integer status) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        user.setStatus(status);
        userService.updateById(user);
        return Result.success(null);
    }

    // ===== 数据统计（大屏用）=====

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.count(new QueryWrapper<User>().eq("role", 0)));
        stats.put("totalMerchants", userService.count(new QueryWrapper<User>().eq("role", 1).eq("status", 1)));
        stats.put("pendingMerchants", userService.count(new QueryWrapper<User>().eq("role", 1).eq("status", 0)));
        stats.put("totalProducts", productService.count());
        stats.put("availableProducts", productService.count(new QueryWrapper<Product>().eq("status", 0)));
        stats.put("completedOrders", orderService.count(new QueryWrapper<Order>().eq("status", 3)));
        stats.put("donationOrders", orderService.count(new QueryWrapper<Order>().eq("order_type", 1).eq("status", 3)));

        List<Order> completedSaleOrders = orderService.list(
                new QueryWrapper<Order>().eq("status", 3).eq("order_type", 0));
        BigDecimal totalGmv = completedSaleOrders.stream()
                .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalGmv", totalGmv);
        stats.put("monthlyOrders", orderMapper.getMonthlyOrderStats());
        stats.put("categoryStats", orderMapper.getCategoryStats());
        return Result.success(stats);
    }

    // ===== 商品监管 =====

    @GetMapping("/products")
    public Result<List<Product>> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("brand", keyword).or().like("description", keyword).or().like("category", keyword));
        }
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        return Result.success(productService.list(qw));
    }

    @DeleteMapping("/products/{id}")
    public Result<String> removeProduct(@PathVariable Integer id) {
        if (productService.getById(id) == null) return Result.error("商品不存在");
        productService.removeById(id);
        return Result.success("已强制下架");
    }

    // ===== 捐赠管理 =====

    // 查询所有捐赠物品，附带发布者用户名
    @GetMapping("/donations")
    public Result<List<Map<String, Object>>> getDonations(
            @RequestParam(required = false) Integer status) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.eq("publish_type", 1);
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        List<Product> products = productService.list(qw);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("product", p);
            User user = userService.getById(p.getUserId());
            item.put("donorName", user != null ? user.getUsername() : "未知用户");
            result.add(item);
        }
        return Result.success(result);
    }

    // 管理员处理捐赠：填写实际去向并标记为已处理（status=1）
    @PostMapping("/donations/{id}/process")
    public Result<String> processDonation(@PathVariable Integer id,
                                          @RequestParam String destination) {
        Product product = productService.getById(id);
        if (product == null) return Result.error("物品不存在");
        if (product.getPublishType() != 1) return Result.error("该物品不是捐赠物品");
        product.setDestination(destination);
        product.setStatus(1); // 1=已处理/已转交
        productService.updateById(product);
        return Result.success("已完成捐赠处理");
    }

    // ===== 退款/纠纷处理 =====

    // 查询所有退款申请，附带订单信息
    @GetMapping("/refunds")
    public Result<List<Map<String, Object>>> getAllRefunds(
            @RequestParam(required = false) Integer status) {
        QueryWrapper<Refund> qw = new QueryWrapper<>();

        if (status != null) {
            if (status == -1) {
                // -1 代表查询已处理的（1=已通过，2=已拒绝）
                qw.in("status", 1, 2);
            } else {
                qw.eq("status", status);
            }
        } else {
            qw.eq("status", 0); // 默认查待处理
        }
        qw.orderByDesc("create_time");
        List<Refund> refunds = refundMapper.selectList(qw);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Refund r : refunds) {
            Map<String, Object> item = new HashMap<>();
            item.put("refund", r);
            Order order = orderService.getById(r.getOrderId());
            item.put("order", order);
            User buyer = userService.getById(r.getBuyerId());
            item.put("buyerName", buyer != null ? buyer.getUsername() : "未知");
            result.add(item);
        }
        return Result.success(result);
    }

    // 处理退款申请（status: 1=通过, 2=拒绝）
    @PostMapping("/refunds/handle")
    public Result<String> handleRefund(@RequestParam Integer refundId,
                                       @RequestParam Integer status) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) return Result.error("申请不存在");
        refund.setStatus(status);
        refundMapper.updateById(refund);
        return Result.success(status == 1 ? "已通过退款" : "已拒绝退款");
    }
    // ===== 用户综合管理 =====

    @GetMapping("/users")
    public Result<List<User>> getAllUsers(
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) String keyword) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (role != null) {
            qw.eq("role", role);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.like("username", keyword);
        }
        qw.orderByDesc("create_time");
        return Result.success(userService.list(qw));
    }

    // 修改用户状态（比如封禁或解封：0=待审核/被限制, 1=正常, 2=封禁）
    @PostMapping("/users/status")
    public Result<String> updateUserStatus(@RequestParam Integer userId, @RequestParam Integer status) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");

        // 防止管理员修改其他管理员的状态
        if (user.getRole() != null && user.getRole() == 2) {
            return Result.error("无法修改管理员账号状态");
        }

        user.setStatus(status);
        userService.updateById(user);
        return Result.success("状态更新成功");
    }
}
