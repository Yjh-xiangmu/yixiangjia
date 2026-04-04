package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("orders") // 对应数据库的 orders 表
public class Order {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String orderNo;     // 订单编号
    private Integer buyerId;    // 买家ID
    private Integer sellerId;   // 卖家/商家ID
    private Integer productId;  // 物品ID
    private Integer orderType;  // 订单类型：0二手交易，1公益捐赠
    private BigDecimal totalAmount; // 订单金额
    private Integer status;     // 状态：0待付款/待确认, 1已付款/待发货, 2运输中, 3已签收/已完成
    private String logisticsNo; // 物流单号
    private String receiverAddress; // 收货地址
    private Date createTime;    // 创建时间
}