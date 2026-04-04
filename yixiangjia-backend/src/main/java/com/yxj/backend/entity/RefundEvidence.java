package com.yxj.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("refund_evidence")
public class RefundEvidence {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer refundId;    // 关联退款申请ID
    private Integer uploaderId;  // 上传者ID（用户或管理员）
    private String evidenceUrl;  // 凭证图片URL
    private String note;         // 补充说明
    private Date createTime;
}
