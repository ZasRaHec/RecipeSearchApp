package com.recipefinder.app.models;

import java.util.Date;

public class RecipeHistory {
    private int id;
    private int userId;
    private Recipe recipe;
    private Date usedAt;

    // Конструкторы
    public RecipeHistory() {}

    public RecipeHistory(int userId, Recipe recipe) {
        this.userId = userId;
        this.recipe = recipe;
        this.usedAt = new Date();
    }

    public RecipeHistory(int id, int userId, Recipe recipe, Date usedAt) {
        this.id = id;
        this.userId = userId;
        this.recipe = recipe;
        this.usedAt = usedAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public Date getUsedAt() {
        return usedAt;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    public void setUsedAt(Date usedAt) {
        this.usedAt = usedAt;
    }

    @Override
    public String toString() {
        return "RecipeHistory{" +
                "id=" + id +
                ", userId=" + userId +
                ", recipe=" + (recipe != null ? recipe.getTitle() : "null") +
                ", usedAt=" + usedAt +
                '}';
    }
}