package com.delicious.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.delicious.entity.*;
import com.delicious.mapper.*;
import com.delicious.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatServiceImpl implements StatService {

    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private RecipeMapper recipeMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private IngredientMapper ingredientMapper;

    @Override
    public List<Map<String, Object>> getCategoryRecipeCount() {
        List<Category> categories = categoryMapper.selectList(null);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Category category : categories) {
            long count = recipeMapper.selectCount(
                    new LambdaQueryWrapper<Recipe>()
                            .eq(Recipe::getCategoryId, category.getId()));
            Map<String, Object> item = new HashMap<>();
            item.put("name", category.getName());
            item.put("value", count);
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("recipeCount", recipeMapper.selectCount(null));
        overview.put("userCount", userMapper.selectCount(null));
        overview.put("ingredientCount", ingredientMapper.selectCount(null));
        overview.put("categoryCount", categoryMapper.selectCount(null));
        return overview;
    }
}
