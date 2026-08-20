package com.delicious.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.delicious.entity.Category;
import com.delicious.mapper.CategoryMapper;
import com.delicious.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> listAll() {
        return list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder));
    }

    @Override
    public Category create(Category category) {
        save(category);
        return category;
    }

    @Override
    public Category update(Category category) {
        updateById(category);
        return getById(category.getId());
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
