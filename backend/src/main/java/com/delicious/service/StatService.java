package com.delicious.service;

import java.util.List;
import java.util.Map;

public interface StatService {

    /** 分类菜谱数量统计 */
    List<Map<String, Object>> getCategoryRecipeCount();

    /** 总览: 菜谱总数、用户总数、食材总数 */
    Map<String, Object> getOverview();
}
