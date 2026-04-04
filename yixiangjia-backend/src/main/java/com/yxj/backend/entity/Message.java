package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer senderId;
    private Integer receiverId;
    private Integer productId;   // 关联商品ID（可选）
    private String content;      // 消息内容（文字或图片URL）
    private Integer msgType;     // 0=文本, 1=图片
    private Integer isRead;      // 0=未读, 1=已读
    private Date createTime;
}
