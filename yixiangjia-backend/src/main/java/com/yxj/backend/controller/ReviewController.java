package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Review;
import com.yxj.backend.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private ReviewMapper reviewMapper;

    // 提交评价
    @PostMapping("/submit")
    public Result<String> submitReview(@RequestBody Review review) {
        QueryWrapper<Review> qw = new QueryWrapper<>();
        qw.eq("order_id", review.getOrderId());
        if (reviewMapper.selectCount(qw) > 0) {
            return Result.error("该订单已评价过了");
        }
        review.setCreateTime(new Date());
        reviewMapper.insert(review);
        return Result.success("评价成功");
    }

    // 获取该用户已评价过的订单ID列表（用于前端判断哪些订单已评价）
    @GetMapping("/myReviewedOrderIds")
    public Result<List<Integer>> getMyReviewedOrderIds(@RequestParam Integer userId) {
        QueryWrapper<Review> qw = new QueryWrapper<>();
        qw.eq("reviewer_id", userId);
        List<Review> reviews = reviewMapper.selectList(qw);
        List<Integer> orderIds = reviews.stream()
                .map(Review::getOrderId)
                .collect(Collectors.toList());
        return Result.success(orderIds);
    }

    // 查询某个卖家收到的历史评价（商品详情页展示用）
    @GetMapping("/bySeller")
    public Result<List<Review>> getReviewsBySeller(@RequestParam Integer sellerId) {
        return Result.success(reviewMapper.getReviewsBySeller(sellerId));
    }
}

