package com.delicious.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.delicious.common.Result;
import com.delicious.config.JwtInterceptor;
import com.delicious.entity.Ingredient;
import com.delicious.service.IngredientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    @Autowired
    private IngredientService ingredientService;

    /** 公开: 分页搜索食材 */
    @GetMapping
    public Result<Page<Ingredient>> list(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "12") Integer size,
                                          @RequestParam(required = false) String keyword) {
        return Result.success(ingredientService.searchPage(page, size, keyword));
    }

    /** 需登录: 新增食材 */
    @PostMapping
    public Result<Ingredient> create(@RequestBody Ingredient ingredient) {
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success("添加成功", ingredientService.create(ingredient, userId));
    }

    /** 需登录: 更新食材 */
    @PutMapping("/{id}")
    public Result<Ingredient> update(@PathVariable Long id, @RequestBody Ingredient ingredient) {
        ingredient.setId(id);
        Long userId = JwtInterceptor.getCurrentUserId();
        return Result.success("更新成功", ingredientService.update(ingredient, userId));
    }

    /** 需登录: 删除食材 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long userId = JwtInterceptor.getCurrentUserId();
        ingredientService.delete(id, userId);
        return Result.success("删除成功");
    }
}
