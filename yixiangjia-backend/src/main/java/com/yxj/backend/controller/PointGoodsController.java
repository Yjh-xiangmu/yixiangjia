package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.PointExchange;
import com.yxj.backend.entity.PointGoods;
import com.yxj.backend.entity.User;
import com.yxj.backend.mapper.PointExchangeMapper;
import com.yxj.backend.mapper.PointGoodsMapper;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/points")
public class PointGoodsController {

    @Autowired
    private PointGoodsMapper pointGoodsMapper;

    @Autowired
    private PointExchangeMapper pointExchangeMapper;

    @Autowired
    private UserService userService;

    // ===== 用户端 =====
    /** 用户确认收货 */
    @PostMapping("/receive")
    public Result<String> receive(@RequestParam Integer exchangeId) {
        PointExchange exchange = pointExchangeMapper.selectById(exchangeId);
        if (exchange == null) {
            return Result.error("兑换记录不存在");
        }
        if (exchange.getStatus() != 1) {
            return Result.error("当前状态无法确认收货");
        }

        // 更新状态为 2=已完成
        exchange.setStatus(2);
        pointExchangeMapper.updateById(exchange);

        return Result.success("确认收货成功");
    }
    /** 查询积分商品列表 */
    @GetMapping("/goods")
    public Result<List<PointGoods>> listGoods() {
        QueryWrapper<PointGoods> qw = new QueryWrapper<>();
        qw.gt("stock", 0).orderByDesc("create_time");
        return Result.success(pointGoodsMapper.selectList(qw));
    }

    /** 用户兑换积分商品 */
    @PostMapping("/exchange")
    public Result<String> exchange(@RequestParam Integer userId,
                                   @RequestParam Integer goodsId,
                                   @RequestParam String receiverAddress) {
        PointGoods goods = pointGoodsMapper.selectById(goodsId);
        if (goods == null) return Result.error("商品不存在");
        if (goods.getStock() <= 0) return Result.error("库存不足");

        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        if (user.getPoints() < goods.getRequiredPoints()) {
            return Result.error("积分不足，当前积分：" + user.getPoints() + "，需要：" + goods.getRequiredPoints());
        }

        // 扣减积分
        user.setPoints(user.getPoints() - goods.getRequiredPoints());
        userService.updateById(user);

        // 扣减库存
        goods.setStock(goods.getStock() - 1);
        pointGoodsMapper.updateById(goods);

        // 创建兑换记录
        PointExchange exchange = new PointExchange();
        exchange.setUserId(userId);
        exchange.setGoodsId(goodsId);
        exchange.setPointsCost(goods.getRequiredPoints());
        exchange.setStatus(0);
        exchange.setReceiverAddress(receiverAddress);
        exchange.setCreateTime(new Date());
        pointExchangeMapper.insert(exchange);

        return Result.success("兑换成功！等待商家发货，当前剩余积分：" + user.getPoints());
    }

    /** 用户查询自己的兑换记录 */
    @GetMapping("/myExchanges")
    public Result<List<Map<String, Object>>> myExchanges(@RequestParam Integer userId) {
        QueryWrapper<PointExchange> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time");
        List<PointExchange> list = pointExchangeMapper.selectList(qw);

        List<Map<String, Object>> result = new ArrayList<>();
        for (PointExchange ex : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("exchange", ex);
            PointGoods goods = pointGoodsMapper.selectById(ex.getGoodsId());
            item.put("goods", goods);
            result.add(item);
        }
        return Result.success(result);
    }

    // ===== 商家端 =====

    /** 查询所有待处理兑换订单 */
    @GetMapping("/exchangeOrders")
    public Result<List<Map<String, Object>>> getExchangeOrders(@RequestParam(required = false) Integer status) {
        QueryWrapper<PointExchange> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        List<PointExchange> list = pointExchangeMapper.selectList(qw);

        List<Map<String, Object>> result = new ArrayList<>();
        for (PointExchange ex : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("exchange", ex);
            PointGoods goods = pointGoodsMapper.selectById(ex.getGoodsId());
            item.put("goods", goods);
            User user = userService.getById(ex.getUserId());
            item.put("username", user != null ? user.getUsername() : "未知");
            result.add(item);
        }
        return Result.success(result);
    }

    /** 发货（填写物流单号） */
    @PostMapping("/ship")
    public Result<String> ship(@RequestParam Integer exchangeId, @RequestParam(required = false) String logisticsNo) {
        PointExchange exchange = pointExchangeMapper.selectById(exchangeId);
        if (exchange == null) return Result.error("兑换记录不存在");
        exchange.setStatus(1);
        if (logisticsNo != null) exchange.setLogisticsNo(logisticsNo);
        pointExchangeMapper.updateById(exchange);
        return Result.success("发货成功");
    }

    // ===== 管理员端 =====

    /** 查询所有积分商品（含库存为0的） */
    @GetMapping("/allGoods")
    public Result<List<PointGoods>> allGoods() {
        QueryWrapper<PointGoods> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        return Result.success(pointGoodsMapper.selectList(qw));
    }

    /** 新增积分商品 */
    @PostMapping("/goods/add")
    public Result<String> addGoods(@RequestBody PointGoods goods) {
        goods.setCreateTime(new Date());
        pointGoodsMapper.insert(goods);
        return Result.success("商品已添加");
    }

    /** 更新积分商品 */
    @PutMapping("/goods/{id}")
    public Result<String> updateGoods(@PathVariable Integer id, @RequestBody PointGoods goods) {
        goods.setId(id);
        pointGoodsMapper.updateById(goods);
        return Result.success("商品已更新");
    }

    /** 删除积分商品 */
    @DeleteMapping("/goods/{id}")
    public Result<String> deleteGoods(@PathVariable Integer id) {
        pointGoodsMapper.deleteById(id);
        return Result.success("商品已删除");
    }
}
