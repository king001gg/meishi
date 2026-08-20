package com.delicious.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.delicious.common.Result;
import com.delicious.config.JwtInterceptor;
import com.delicious.entity.Favorite;
import com.delicious.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /** 收藏/取消收藏 */
    @PostMapping("/{recipeId}")
    public Result<?> toggle(@PathVariable Long recipeId) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean isFavorited = favoriteService.toggle(userId, recipeId);
        return Result.success(isFavorited ? "已收藏" : "已取消收藏", isFavorited);
    }

    /** 我的收藏列表 */
    @GetMapping
    public Result<Page<Favorite>> myFavorites(@RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "12") Integer size) {
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success(favoriteService.getMyFavorites(userId, page, size));
    }
}
