package com.delicious.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class RecipeDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多100字")
    private String title;

    private String description;
    private String coverImage;
    private Integer cookingTime;

    @NotNull(message = "难度不能为空")
    private Integer difficulty;

    private Integer servings;
    private String steps;
    private Long categoryId;
    private String status;
    private List<RecipeIngredientItem> ingredients;

    public RecipeDTO() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public Integer getCookingTime() { return cookingTime; }
    public void setCookingTime(Integer cookingTime) { this.cookingTime = cookingTime; }
    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<RecipeIngredientItem> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredientItem> ingredients) { this.ingredients = ingredients; }

    // ─── inner class ───
    public static class RecipeIngredientItem {
        private Long ingredientId;
        private String amount;
        private String unit;
        private Integer sortOrder;

        public RecipeIngredientItem() {}

        public Long getIngredientId() { return ingredientId; }
        public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }
        public String getAmount() { return amount; }
        public void setAmount(String amount) { this.amount = amount; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public Integer getSortOrder() { return sortOrder; }
        public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    }
}
