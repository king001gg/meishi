package com.delicious.dto;

/**
 * 智能菜谱生成请求
 */
public class AgentRecipeGenRequest {

    /** 用户拥有的食材（逗号或空格分隔） */
    private String ingredients;

    /** 偏好（如：辣的、素食、低脂） */
    private String preferences;

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public String getPreferences() { return preferences; }
    public void setPreferences(String preferences) { this.preferences = preferences; }
}
