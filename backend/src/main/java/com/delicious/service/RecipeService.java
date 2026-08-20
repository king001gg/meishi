package com.delicious.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.dto.RecipeDTO;
import com.delicious.dto.RecipeQueryDTO;
import com.delicious.entity.Recipe;

public interface RecipeService extends IService<Recipe> {

    /** 分页搜索菜谱(公开) */
    Page<Recipe> searchPage(RecipeQueryDTO query);

    /** 菜谱详情(含关联食材、用户信息) */
    Recipe getDetail(Long id);

    /** 发布菜谱 */
    Recipe create(RecipeDTO dto, Long userId);

    /** 更新菜谱(校验权限) */
    Recipe update(Long id, RecipeDTO dto, Long userId);

    /** 删除菜谱(校验权限) */
    void delete(Long id, Long userId);
}
