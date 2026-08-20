package com.delicious.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    /** 查询所有分类, 按 sortOrder 排序 */
    List<Category> listAll();

    /** 新增分类 */
    Category create(Category category);

    /** 更新分类 */
    Category update(Category category);

    /** 删除分类 */
    void delete(Long id);
}
