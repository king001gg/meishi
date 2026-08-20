package com.delicious.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.entity.Ingredient;

public interface IngredientService extends IService<Ingredient> {

    /** 分页搜索食材 */
    Page<Ingredient> searchPage(Integer page, Integer size, String keyword);

    /** 新增食材 */
    Ingredient create(Ingredient ingredient, Long userId);

    /** 更新食材(校验权限) */
    Ingredient update(Ingredient ingredient, Long userId);

    /** 删除食材(校验权限) */
    void delete(Long id, Long userId);
}
