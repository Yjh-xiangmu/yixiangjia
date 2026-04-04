package com.yxj.backend.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yxj.backend.dto.CreateOrderDTO;
import com.yxj.backend.entity.Cart;
import com.yxj.backend.entity.Order;
import com.yxj.backend.entity.Product;
import com.yxj.backend.mapper.OrderMapper;
import com.yxj.backend.service.CartService;
import com.yxj.backend.service.OrderService;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartService cartService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(CreateOrderDTO dto) {
        // 场景1：购物车批量结算
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            for (Integer cartId : dto.getCartIds()) {
                Cart cart = cartService.getById(cartId);
                if (cart != null) {
                    processSingleOrder(cart.getProductId(), dto);
                    // 下单成功后，清理购物车里的这条记录
                    cartService.removeById(cartId);
                }
            }
        }
        // 场景2：商品页直接购买
        else if (dto.getProductId() != null) {
            processSingleOrder(dto.getProductId(), dto);

            // 直接购买成功后，把该商品从这个买家的购物车里强制清掉
            QueryWrapper<Cart> cartQw = new QueryWrapper<>();
            cartQw.eq("user_id", dto.getBuyerId()).eq("product_id", dto.getProductId());
            cartService.remove(cartQw);
        } else {
            throw new RuntimeException("下单参数错误");
        }
    }

    private void processSingleOrder(Integer productId, CreateOrderDTO dto) {
        Product product = productService.getById(productId);
        if (product == null || product.getStatus() != 0) {
            throw new RuntimeException("商品 [" + (product != null ? product.getCategory() : "未知") + "] 不存在或已被买走啦");
        }

        // 加强身份校验，防止包装类判断失效或空指针
        if (product.getUserId() != null && dto.getBuyerId() != null &&
                product.getUserId().intValue() == dto.getBuyerId().intValue()) {
            throw new RuntimeException("不能购买自己发布的闲置哦");
        }

        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setBuyerId(dto.getBuyerId());
        order.setSellerId(product.getUserId());
        order.setProductId(product.getId());
        order.setOrderType(product.getPublishType());
        order.setTotalAmount(product.getPrice());

        order.setStatus(product.getPublishType() == 0 ? 1 : 0);
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setCreateTime(new Date());

        this.save(order);

        product.setStatus(1);
        productService.updateById(product);
    }
}