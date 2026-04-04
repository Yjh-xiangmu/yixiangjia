package com.yxj.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yxj.backend.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    // 近6个月每月订单量（管理员数据大屏用）
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM orders " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY month ASC")
    List<Map<String, Object>> getMonthlyOrderStats();

    // 已完成订单的商品品类分布（管理员数据大屏用）
    @Select("SELECT p.category as name, COUNT(*) as value " +
            "FROM orders o LEFT JOIN product p ON o.product_id = p.id " +
            "WHERE o.status = 3 " +
            "GROUP BY p.category")
    List<Map<String, Object>> getCategoryStats();
}
