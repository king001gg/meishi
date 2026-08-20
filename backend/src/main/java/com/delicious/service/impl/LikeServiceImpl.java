package com.delicious.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.delicious.entity.Like;
import com.delicious.entity.Recipe;
import com.delicious.mapper.LikeMapper;
import com.delicious.mapper.RecipeMapper;
import com.delicious.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl extends ServiceImpl<LikeMapper, Like> implements LikeService {

    @Autowired
    private RecipeMapper recipeMapper;

    @Override
    @Transactional
    public boolean toggle(Long userId, Long recipeId) {
        Like exist = getOne(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getRecipeId, recipeId));

        if (exist != null) {
            removeById(exist.getId());
            return false; // 已取消点赞
        } else {
            Like like = new Like();
            like.setUserId(userId);
            like.setRecipeId(recipeId);
            save(like);
            return true; // 已点赞
        }
    }

    @Override
    public boolean isLiked(Long userId, Long recipeId) {
        if (userId == null) return false;
        return count(new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, userId)
                .eq(Like::getRecipeId, recipeId)) > 0;
    }

    @Override
    public Long getLikeCount(Long recipeId) {
        return count(new LambdaQueryWrapper<Like>()
                .eq(Like::getRecipeId, recipeId));
    }

    @Override
    public Page<Like> getMyLikes(Long userId, Integer page, Integer size) {
        Page<Like> result = page(
                new Page<>(page, size),
                new LambdaQueryWrapper<Like>()
                        .eq(Like::getUserId, userId)
                        .orderByDesc(Like::getCreatedAt));

        for (Like like : result.getRecords()) {
            Recipe recipe = recipeMapper.selectById(like.getRecipeId());
            if (recipe != null) recipe.setUserId(null);
            like.setRecipe(recipe);
        }
        return result;
    }
}
