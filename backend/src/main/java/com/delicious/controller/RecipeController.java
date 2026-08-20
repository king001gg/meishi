package com.delicious.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.delicious.common.Result;
import com.delicious.config.JwtInterceptor;
import com.delicious.dto.RecipeDTO;
import com.delicious.dto.RecipeQueryDTO;
import com.delicious.entity.Recipe;
import com.delicious.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    /** 公开: 分页搜索菜谱 */
    @GetMapping
    public Result<Page<Recipe>> list(RecipeQueryDTO query) {
        return Result.success(recipeService.searchPage(query));
    }

    /** 公开: 菜谱详情 */
    @GetMapping("/{id}")
    public Result<Recipe> detail(@PathVariable Long id) {
        return Result.success(recipeService.getDetail(id));
    }

    /** 需登录: 发布菜谱 */
    @PostMapping
    public Result<Recipe> create(@Valid @RequestBody RecipeDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success("发布成功", recipeService.create(dto, userId));
    }

    /** 需登录: 更新菜谱 */
    @PutMapping("/{id}")
    public Result<Recipe> update(@PathVariable Long id, @Valid @RequestBody RecipeDTO dto) {
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success("更新成功", recipeService.update(id, dto, userId));
    }

    /** 需登录: 删除菜谱 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        recipeService.delete(id, userId);
        return Result.success("删除成功");
    }
}
