package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Favorite;
import com.yxj.backend.entity.Product;
import com.yxj.backend.mapper.FavoriteMapper;
import com.yxj.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductService productService; // 注入商品服务查详情

    @PostMapping("/toggle")
    public Result<String> toggleFavorite(@RequestBody Favorite favorite) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", favorite.getUserId())
                .eq("product_id", favorite.getProductId());

        Favorite existObj = favoriteMapper.selectOne(queryWrapper);
        if (existObj != null) {
            favoriteMapper.deleteById(existObj.getId());
            return Result.success("已取消收藏");
        } else {
            favorite.setCreateTime(new Date());
            favoriteMapper.insert(favorite);
            return Result.success("收藏成功");
        }
    }

    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Integer userId, @RequestParam Integer productId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("product_id", productId);
        return Result.success(favoriteMapper.selectCount(queryWrapper) > 0);
    }

    // 新增：获取当前用户的收藏列表
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getMyFavorites(@RequestParam Integer userId) {
        QueryWrapper<Favorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        List<Favorite> favorites = favoriteMapper.selectList(queryWrapper);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Favorite fav : favorites) {
            Product product = productService.getById(fav.getProductId());
            if (product != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("favoriteId", fav.getId());
                map.put("product", product);
                resultList.add(map);
            }
        }
        return Result.success(resultList);
    }
}