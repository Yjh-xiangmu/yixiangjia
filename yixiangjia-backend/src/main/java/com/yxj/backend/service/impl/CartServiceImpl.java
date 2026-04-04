package com.yxj.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxj.backend.entity.Cart;
import com.yxj.backend.entity.Product;
import com.yxj.backend.mapper.CartMapper;
import com.yxj.backend.service.CartService;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private ProductService productService;

    @Override
    public void addToCart(Cart cart) {
        // 1. 查询商品是否存在以及商品的状态
        Product product = productService.getById(cart.getProductId());
        if (product == null || product.getStatus() != 0) {
            throw new RuntimeException("该商品不存在或已被买走啦");
        }

        // 防御性拦截：如果前端没传用户ID，直接拦住，防止查出空指针漏洞
        if (cart.getUserId() == null) {
            throw new RuntimeException("加入失败：无法获取当前登录用户信息");
        }

        // 2. 核心校验：加强版身份核对，绝对禁止自己加自己的闲置
        if (product.getUserId() != null &&
                product.getUserId().intValue() == cart.getUserId().intValue()) {
            throw new RuntimeException("不能将自己发布的闲置加入购物车哦");
        }

        // 3. 核心校验：二手商品只有一件，不能重复加入
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", cart.getUserId())
                .eq("product_id", cart.getProductId());
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("该商品已经在您的购物车里了，去购物车结算吧");
        }

        // 4. 校验通过，强制数量为1，加入购物车
        cart.setQuantity(1); // 二手衣物只能是一件
        cart.setCreateTime(new Date());
        this.save(cart);
    }
}