package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Refund;
import com.yxj.backend.entity.RefundEvidence;
import com.yxj.backend.mapper.RefundEvidenceMapper;
import com.yxj.backend.mapper.RefundMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/refund")
public class RefundController {

    @Autowired
    private RefundMapper refundMapper;

    @Autowired
    private RefundEvidenceMapper refundEvidenceMapper;

    // 用户申请退款（同一订单不能重复申请待处理/已通过的）
    @PostMapping("/apply")
    public Result<String> applyRefund(@RequestBody Refund refund) {
        QueryWrapper<Refund> qw = new QueryWrapper<>();
        qw.eq("order_id", refund.getOrderId()).in("status", 0, 1);
        if (refundMapper.selectCount(qw) > 0) {
            return Result.error("该订单已有退款申请，请等待处理");
        }
        refund.setStatus(0);
        refund.setCreateTime(new Date());
        refundMapper.insert(refund);

        // 如果初次申请时附带了凭证，同步记录到凭证表
        if (refund.getEvidenceUrl() != null && !refund.getEvidenceUrl().isEmpty()) {
            RefundEvidence ev = new RefundEvidence();
            ev.setRefundId(refund.getId());
            ev.setUploaderId(refund.getBuyerId());
            ev.setEvidenceUrl(refund.getEvidenceUrl());
            ev.setNote("初始申请凭证");
            ev.setCreateTime(new Date());
            refundEvidenceMapper.insert(ev);
        }
        return Result.success("退款申请已提交，等待管理员处理");
    }

    // 查询用户自己的退款记录
    @GetMapping("/myList")
    public Result<List<Refund>> getMyRefunds(@RequestParam Integer userId) {
        QueryWrapper<Refund> qw = new QueryWrapper<>();
        qw.eq("buyer_id", userId).orderByDesc("create_time");
        return Result.success(refundMapper.selectList(qw));
    }

    // 补充退款凭证（可多次上传）
    @PostMapping("/addEvidence")
    public Result<String> addEvidence(@RequestBody RefundEvidence evidence) {
        // 验证退款申请存在且处于待处理状态
        Refund refund = refundMapper.selectById(evidence.getRefundId());
        if (refund == null) return Result.error("退款申请不存在");
        if (refund.getStatus() != 0) return Result.error("该退款申请已处理，无法继续补充凭证");

        evidence.setCreateTime(new Date());
        refundEvidenceMapper.insert(evidence);
        return Result.success("凭证已补充，管理员将尽快查看");
    }

    // 查询某退款申请的所有补充凭证
    @GetMapping("/evidences")
    public Result<List<RefundEvidence>> getEvidences(@RequestParam Integer refundId) {
        QueryWrapper<RefundEvidence> qw = new QueryWrapper<>();
        qw.eq("refund_id", refundId).orderByAsc("create_time");
        return Result.success(refundEvidenceMapper.selectList(qw));
    }
}
