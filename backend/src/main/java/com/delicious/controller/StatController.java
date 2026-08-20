package com.delicious.controller;

import com.delicious.common.Result;
import com.delicious.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatController {

    @Autowired
    private StatService statService;

    /** 分类菜谱分布 (饼图数据) */
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> categoryStats() {
        return Result.success(statService.getCategoryRecipeCount());
    }

    /** 总览统计 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(statService.getOverview());
    }
}
