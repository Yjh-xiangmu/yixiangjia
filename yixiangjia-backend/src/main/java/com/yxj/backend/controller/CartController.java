package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Cart;
import com.yxj.backend.entity.Product;
import com.yxj.backend.service.CartService;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // 加入购物车
    @PostMapping("/add")
    public Result<String> addToCart(@RequestBody Cart cart) {
        try {
            cartService.addToCart(cart);
            return Result.success("加入购物车成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取购物车列表（带商品详细信息）
    @GetMapping("/list")
    public Result<List<Cart>> getCartList(@RequestParam Integer userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        List<Cart> cartList = cartService.list(queryWrapper);

        // 遍历购物车，把商品图片、价格等信息查出来塞进去给前端用
        for (Cart cart : cartList) {
            Product product = productService.getById(cart.getProductId());
            if (product != null) {
                cart.setProductImageUrl(product.getImageUrl());
                cart.setProductCategory(product.getCategory());
                cart.setProductPrice(product.getPrice());
            }
        }
        return Result.success(cartList);
    }

    // 从购物车移除单件
    @DeleteMapping("/{id}")
    public Result<String> removeCart(@PathVariable Integer id) {
        cartService.removeById(id);
        return Result.success("移除成功");
    }
}