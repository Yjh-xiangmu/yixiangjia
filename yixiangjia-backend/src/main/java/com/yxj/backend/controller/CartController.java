package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Cart;
import com.yxj.backend.entity.Product;
import com.yxj.backend.service.CartService;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @PostMapping("/add")
    public Result<Void> addCart(@RequestBody Cart cart) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", cart.getUserId()).eq("product_id", cart.getProductId());
        Cart existCart = cartService.getOne(queryWrapper);

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + 1);
            cartService.updateById(existCart);
        } else {
            cart.setQuantity(1);
            cart.setCreateTime(new Date());
            cartService.save(cart);
        }
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getCartList(@RequestParam Integer userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        List<Cart> cartList = cartService.list(queryWrapper);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Cart cart : cartList) {
            Product product = productService.getById(cart.getProductId());
            if (product != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", cart.getId());
                map.put("productId", product.getId());
                map.put("quantity", cart.getQuantity());
                map.put("imageUrl", product.getImageUrl());
                map.put("description", product.getDescription());
                map.put("price", product.getPrice());
                map.put("publishType", product.getPublishType());
                resultList.add(map);
            }
        }
        return Result.success(resultList);
    }

    @DeleteMapping("/remove/{id}")
    public Result<Void> removeCart(@PathVariable Integer id) {
        cartService.removeById(id);
        return Result.success();
    }
}