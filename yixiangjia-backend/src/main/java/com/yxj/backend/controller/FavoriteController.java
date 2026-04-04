package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Favorite;
import com.yxj.backend.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteMapper favoriteMapper;

    // 切换收藏状态（如果没有就收藏，如果有就取消）
    @PostMapping("/toggle")
    public Result<String> toggleFavorite(@RequestBody Favorite favorite) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", favorite.getUserId())
                .eq("product_id", favorite.getProductId());

        Favorite existObj = favoriteMapper.selectOne(queryWrapper);
        if (existObj != null) {
            // 已存在，执行取消收藏
            favoriteMapper.deleteById(existObj.getId());
            return Result.success("已取消收藏");
        } else {
            // 不存在，执行加入收藏
            favorite.setCreateTime(new Date());
            favoriteMapper.insert(favorite);
            return Result.success("收藏成功");
        }
    }

    // 查询当前用户是否收藏了某个商品
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Integer userId, @RequestParam Integer productId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("product_id", productId);
        return Result.success(favoriteMapper.selectCount(queryWrapper) > 0);
    }
}