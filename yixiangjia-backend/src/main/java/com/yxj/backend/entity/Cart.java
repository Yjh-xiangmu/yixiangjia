package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer productId;
    private Integer quantity;
    private Date createTime;

    // 下面这几个字段数据库里没有(exist = false)，是为了给前端展示购物车列表用的
    @TableField(exist = false)
    private String productImageUrl;
    @TableField(exist = false)
    private String productCategory;
    @TableField(exist = false)
    private BigDecimal productPrice;
}