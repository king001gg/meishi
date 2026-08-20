package com.delicious.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.delicious.common.Result;
import com.delicious.config.JwtInterceptor;
import com.delicious.entity.Like;
import com.delicious.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    /** 点赞/取消点赞 */
    @PostMapping("/{recipeId}")
    public Result<?> toggle(@PathVariable Long recipeId) {
        Long userId = JwtInterceptor.getCurrentUserId();
        boolean isLiked = likeService.toggle(userId, recipeId);
        return Result.success(isLiked ? "已点赞" : "已取消点赞", isLiked);
    }

    /** 我的点赞列表 */
    @GetMapping
    public Result<Page<Like>> myLikes(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "12") Integer size) {
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success(likeService.getMyLikes(userId, page, size));
    }
}
