package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("point_goods")
public class PointGoods {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String imageUrl;
    private Integer requiredPoints;
    private Integer stock;
    private Date createTime;
}
