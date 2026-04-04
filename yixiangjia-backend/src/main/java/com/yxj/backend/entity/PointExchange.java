package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("point_exchange")
public class PointExchange {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;       // 兑换用户ID
    private Integer goodsId;      // 兑换商品ID
    private Integer pointsCost;   // 消耗积分数
    private Integer status;       // 0=待发货, 1=已发货, 2=已完成
    private String logisticsNo;   // 物流单号
    private String receiverAddress; // 收货地址
    private Date createTime;
}
