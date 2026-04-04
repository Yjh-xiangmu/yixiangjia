package com.yxj.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yxj.backend.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    // 查询某个卖家收到的所有评价（通过 orders 表关联）
    @Select("SELECT r.* FROM review r " +
            "JOIN orders o ON r.order_id = o.id " +
            "WHERE o.seller_id = #{sellerId} " +
            "ORDER BY r.create_time DESC " +
            "LIMIT 20")
    List<Review> getReviewsBySeller(@Param("sellerId") Integer sellerId);
}
