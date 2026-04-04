package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("refund")
public class Refund {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer orderId;
    private Integer buyerId;
    private String reason;
    private Integer status; // 0=待处理, 1=已通过, 2=已拒绝
    private String evidenceUrl; // 退款凭证图片URL
    private Date createTime;
}
