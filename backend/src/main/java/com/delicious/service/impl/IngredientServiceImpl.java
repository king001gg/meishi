package com.delicious.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.delicious.common.BusinessException;
import com.delicious.entity.Ingredient;
import com.delicious.mapper.IngredientMapper;
import com.delicious.service.IngredientService;
import org.springframework.stereotype.Service;

@Service
public class IngredientServiceImpl extends ServiceImpl<IngredientMapper, Ingredient> implements IngredientService {

    @Override
    public Page<Ingredient> searchPage(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<Ingredient> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Ingredient::getName, keyword);
        }
        wrapper.orderByDesc(Ingredient::getCreatedAt);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public Ingredient create(Ingredient ingredient, Long userId) {
        ingredient.setUserId(userId);
        save(ingredient);
        return ingredient;
    }

    @Override
    public Ingredient update(Ingredient ingredient, Long userId) {
        Ingredient exist = getById(ingredient.getId());
        if (exist == null) {
            throw new BusinessException(404, "食材不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能修改自己上传的食材");
        }
        ingredient.setUserId(exist.getUserId());
        updateById(ingredient);
        return getById(ingredient.getId());
    }

    @Override
    public void delete(Long id, Long userId) {
        Ingredient exist = getById(id);
        if (exist == null) {
            throw new BusinessException(404, "食材不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己上传的食材");
        }
        removeById(id);
    }
}
