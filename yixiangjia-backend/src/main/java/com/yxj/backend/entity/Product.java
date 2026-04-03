package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer publishType;
    private String category;
    private String brand;
    private String conditionLevel;
    private BigDecimal price;
    private String description;
    private String imageUrl;
    private String destination;
    private Integer status;
    private Date createTime;
}