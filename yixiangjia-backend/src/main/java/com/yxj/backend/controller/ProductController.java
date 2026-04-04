package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Product;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody Product product) {
        product.setCreateTime(new Date());
        product.setStatus(0);
        productService.save(product);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Product>> getProductList(
            @RequestParam(required = false) Integer publishType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String conditionLevel,
            @RequestParam(required = false) String keyword) {

        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0);

        if (publishType != null) {
            queryWrapper.eq("publish_type", publishType);
        }
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        if (conditionLevel != null && !conditionLevel.isEmpty()) {
            queryWrapper.eq("condition_level", conditionLevel);
        }
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(w -> w.like("brand", keyword).or().like("description", keyword));
        }

        queryWrapper.orderByDesc("create_time");
        List<Product> list = productService.list(queryWrapper);
        return Result.success(list);
    }

    // 新增：根据ID获取商品详细信息
    @GetMapping("/detail/{id}")
    public Result<Product> getProductDetail(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("物品不存在或已下架");
        }
        return Result.success(product);
    }
    // 在原有的类里面加上这个方法
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product != null) {
            return Result.success(product);
        }
        return Result.error("商品不存在");
    }
}