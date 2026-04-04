package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;
    private Integer reviewerId;
    private Integer score;       // 1-5星
    private String content;
    private Date createTime;
}
