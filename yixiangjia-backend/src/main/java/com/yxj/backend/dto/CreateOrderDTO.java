package com.yxj.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateOrderDTO {
    private Integer productId;      // 直接购买时使用
    private List<Integer> cartIds;  // 购物车批量结算时使用
    private Integer buyerId;        // 买家ID
    private String receiverAddress; // 收货地址
}