package com.yxj.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yxj.backend.entity.Cart;

public interface CartService extends IService<Cart> {
    // 声明加入购物车的方法
    void addToCart(Cart cart);
}