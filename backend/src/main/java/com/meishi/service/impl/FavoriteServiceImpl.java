package com.meishi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meishi.entity.Favorite;
import com.meishi.entity.Recipe;
import com.meishi.mapper.FavoriteMapper;
import com.meishi.mapper.RecipeMapper;
import com.meishi.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private RecipeMapper recipeMapper;

    @Override
    @Transactional
    public boolean toggle(Long userId, Long recipeId) {
        Favorite exist = getOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecipeId, recipeId));

        if (exist != null) {
            removeById(exist.getId());
            return false; // 已取消收藏
        } else {
            Favorite fav = new Favorite();
            fav.setUserId(userId);
            fav.setRecipeId(recipeId);
            save(fav);
            return true; // 已收藏
        }
    }

    @Override
    public boolean isFavorited(Long userId, Long recipeId) {
        if (userId == null) return false;
        return count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecipeId, recipeId)) > 0;
    }

    @Override
    public Page<Favorite> getMyFavorites(Long userId, Integer page, Integer size) {
        Page<Favorite> result = page(
                new Page<>(page, size),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreatedAt));

        // 填充菜谱信息
        for (Favorite fav : result.getRecords()) {
            Recipe recipe = recipeMapper.selectById(fav.getRecipeId());
            if (recipe != null) recipe.setUserId(null); // 不暴露发布者ID
            fav.setRecipe(recipe);
        }
        return result;
    }
}
