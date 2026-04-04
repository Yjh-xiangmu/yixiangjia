package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Refund;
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

    // 用户申请退款
    @PostMapping("/apply")
    public Result<String> applyRefund(@RequestBody Refund refund) {
        // 同一订单不能重复申请
        QueryWrapper<Refund> qw = new QueryWrapper<>();
        qw.eq("order_id", refund.getOrderId()).in("status", 0, 1);
        if (refundMapper.selectCount(qw) > 0) {
            return Result.error("该订单已有退款申请，请等待处理");
        }
        refund.setStatus(0);
        refund.setCreateTime(new Date());
        refundMapper.insert(refund);
        return Result.success("退款申请已提交，等待管理员处理");
    }

    // 查询用户自己的退款记录（key: orderId → refund，前端用于渲染订单行状态）
    @GetMapping("/myList")
    public Result<List<Refund>> getMyRefunds(@RequestParam Integer userId) {
        QueryWrapper<Refund> qw = new QueryWrapper<>();
        qw.eq("buyer_id", userId).orderByDesc("create_time");
        return Result.success(refundMapper.selectList(qw));
    }
}
