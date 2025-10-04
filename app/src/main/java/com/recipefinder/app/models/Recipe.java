package com.recipefinder.app.models;

import java.util.List;
import java.util.ArrayList;

public class Recipe {
    private int id;
    private String title;
    private String description;
    private String instructions;
    private int cookingTime; // в минутах
    private String difficulty; // "easy", "medium", "hard"
    private String imageUrl;
    private List<Ingredient> ingredients;

    // Конструкторы
    public Recipe() {
        this.ingredients = new ArrayList<>();
    }

    public Recipe(String title, String description) {
        this();
        this.title = title;
        this.description = description;
    }

    public Recipe(int id, String title, String description, String instructions,
                  int cookingTime, String difficulty, String imageUrl) {
        this();
        this.id = id;
        this.title = title;
        this.description = description;
        this.instructions = instructions;
        this.cookingTime = cookingTime;
        this.difficulty = difficulty;
        this.imageUrl = imageUrl;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public void setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    // Утилитарные методы
    public void addIngredient(Ingredient ingredient) {
        this.ingredients.add(ingredient);
    }

    public String getCookingTimeText() {
        if (cookingTime < 60) {
            return cookingTime + " мин";
        } else {
            int hours = cookingTime / 60;
            int minutes = cookingTime % 60;
            if (minutes == 0) {
                return hours + " ч";
            } else {
                return hours + " ч " + minutes + " мин";
            }
        }
    }

    public String getDifficultyText() {
        switch (difficulty) {
            case "easy": return "Легко";
            case "medium": return "Средне";
            case "hard": return "Сложно";
            default: return difficulty;
        }
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", cookingTime=" + cookingTime +
                ", difficulty='" + difficulty + '\'' +
                ", ingredients=" + ingredients.size() +
                '}';
    }
}