package com.delicious.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.delicious.common.BusinessException;
import com.delicious.dto.RecipeDTO;
import com.delicious.dto.RecipeQueryDTO;
import com.delicious.entity.*;
import com.delicious.mapper.*;
import com.delicious.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeServiceImpl extends ServiceImpl<RecipeMapper, Recipe> implements RecipeService {

    @Autowired
    private RecipeIngredientMapper recipeIngredientMapper;
    @Autowired
    private IngredientMapper ingredientMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private LikeService likeService;
    @Autowired
    private FavoriteService favoriteService;

    @Override
    public Page<Recipe> searchPage(RecipeQueryDTO query) {
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recipe::getStatus, "PUBLISHED");

        if (query.getCategoryId() != null) {
            wrapper.eq(Recipe::getCategoryId, query.getCategoryId());
        }
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.and(w -> w.like(Recipe::getTitle, query.getKeyword())
                            .or().like(Recipe::getDescription, query.getKeyword()));
        }
        if (query.getUserId() != null) {
            wrapper.eq(Recipe::getUserId, query.getUserId());
        }

        // 排序
        if ("popular".equals(query.getSortBy())) {
            wrapper.orderByDesc(Recipe::getViewCount);
        } else {
            wrapper.orderByDesc(Recipe::getCreatedAt);
        }

        return page(new Page<>(query.getPage(), query.getSize()), wrapper);
    }

    @Override
    public Recipe getDetail(Long id) {
        Recipe recipe = getById(id);
        if (recipe == null) {
            throw new BusinessException(404, "菜谱不存在");
        }

        // 填充关联数据
        fillRecipeDetail(recipe);
        return recipe;
    }

    @Override
    @Transactional
    public Recipe create(RecipeDTO dto, Long userId) {
        Recipe recipe = new Recipe();
        copyFromDTO(dto, recipe);
        recipe.setUserId(userId);
        recipe.setViewCount(0);
        if (StrUtil.isBlank(recipe.getStatus())) {
            recipe.setStatus("PUBLISHED");
        }

        save(recipe);

        // 保存关联食材
        saveRecipeIngredients(recipe.getId(), dto.getIngredients());

        return getDetail(recipe.getId());
    }

    @Override
    @Transactional
    public Recipe update(Long id, RecipeDTO dto, Long userId) {
        Recipe recipe = getById(id);
        if (recipe == null) {
            throw new BusinessException(404, "菜谱不存在");
        }
        if (!recipe.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能修改自己的菜谱");
        }

        copyFromDTO(dto, recipe);
        updateById(recipe);

        // 先删旧关联食材, 再插入新的
        recipeIngredientMapper.delete(
                new LambdaQueryWrapper<RecipeIngredient>()
                        .eq(RecipeIngredient::getRecipeId, id));
        saveRecipeIngredients(id, dto.getIngredients());

        return getDetail(id);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Recipe recipe = getById(id);
        if (recipe == null) {
            throw new BusinessException(404, "菜谱不存在");
        }
        if (!recipe.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的菜谱");
        }

        // 删除关联食材
        recipeIngredientMapper.delete(
                new LambdaQueryWrapper<RecipeIngredient>()
                        .eq(RecipeIngredient::getRecipeId, id));
        removeById(id);
    }

    // ─── 私有方法 ───

    private void copyFromDTO(RecipeDTO dto, Recipe recipe) {
        recipe.setTitle(dto.getTitle());
        recipe.setDescription(dto.getDescription());
        recipe.setCoverImage(dto.getCoverImage());
        recipe.setCookingTime(dto.getCookingTime());
        recipe.setDifficulty(dto.getDifficulty());
        recipe.setServings(dto.getServings());
        recipe.setSteps(dto.getSteps());
        recipe.setCategoryId(dto.getCategoryId());
        if (dto.getStatus() != null) {
            recipe.setStatus(dto.getStatus());
        }
    }

    private void saveRecipeIngredients(Long recipeId, List<RecipeDTO.RecipeIngredientItem> items) {
        if (items == null || items.isEmpty()) return;
        for (int i = 0; i < items.size(); i++) {
            RecipeDTO.RecipeIngredientItem item = items.get(i);
            RecipeIngredient ri = new RecipeIngredient();
            ri.setRecipeId(recipeId);
            ri.setIngredientId(item.getIngredientId());
            ri.setAmount(item.getAmount());
            ri.setUnit(item.getUnit());
            ri.setSortOrder(item.getSortOrder() != null ? item.getSortOrder() : i);
            recipeIngredientMapper.insert(ri);
        }
    }

    private void fillRecipeDetail(Recipe recipe) {
        // 发布者
        if (recipe.getUserId() != null) {
            User user = userMapper.selectById(recipe.getUserId());
            if (user != null) user.setPassword(null);
            recipe.setUser(user);
        }
        // 分类
        if (recipe.getCategoryId() != null) {
            recipe.setCategory(categoryMapper.selectById(recipe.getCategoryId()));
        }
        // 关联食材
        List<RecipeIngredient> riList = recipeIngredientMapper.selectList(
                new LambdaQueryWrapper<RecipeIngredient>()
                        .eq(RecipeIngredient::getRecipeId, recipe.getId())
                        .orderByAsc(RecipeIngredient::getSortOrder));
        for (RecipeIngredient ri : riList) {
            ri.setIngredient(ingredientMapper.selectById(ri.getIngredientId()));
        }
        recipe.setIngredients(riList);

        // 点赞数
        recipe.setLikeCount(likeService.getLikeCount(recipe.getId()));
    }
}
