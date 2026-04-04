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
        return Result.success(productService.list(queryWrapper));
    }

    // 查询某个用户自己发布的所有商品（商家/用户管理自己的商品用）
    @GetMapping("/myList")
    public Result<List<Product>> getMyProducts(@RequestParam Integer userId) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time");
        return Result.success(productService.list(qw));
    }

    // 下架商品（仅状态为0-在售时允许操作）
    @DeleteMapping("/{id}")
    public Result<String> removeProduct(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        if (product.getStatus() != 0) {
            return Result.error("该商品已被购买或已下架，无法操作");
        }
        productService.removeById(id);
        return Result.success("下架成功");
    }

    @GetMapping("/detail/{id}")
    public Result<Product> getProductDetail(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("物品不存在或已下架");
        }
        return Result.success(product);
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product != null) {
            return Result.success(product);
        }
        return Result.error("商品不存在");
    }
}
