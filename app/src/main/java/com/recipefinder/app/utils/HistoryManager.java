package com.recipefinder.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.recipefinder.app.models.Recipe;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistoryManager {

    private static final String PREFS_NAME = "RecipeHistoryPrefs";
    private static final String KEY_HISTORY = "recipe_history";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public HistoryManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Класс для хранения записи истории
    public static class HistoryEntry {
        private Recipe recipe;
        private long timestamp;
        private String dateString;

        public HistoryEntry(Recipe recipe) {
            this.recipe = recipe;
            this.timestamp = System.currentTimeMillis();
            this.dateString = new Date(timestamp).toString();
        }

        // Getters
        public Recipe getRecipe() {
            return recipe;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public String getDateString() {
            return dateString;
        }

        // Setters (нужны для Gson)
        public void setRecipe(Recipe recipe) {
            this.recipe = recipe;
        }

        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        public void setDateString(String dateString) {
            this.dateString = dateString;
        }
    }

    // Добавить рецепт в историю
    public void addToHistory(Recipe recipe) {
        List<HistoryEntry> history = getHistory();

        // Проверяем, нет ли уже такого рецепта в недавней истории
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).getRecipe().getId() == recipe.getId()) {
                // Удаляем старую запись, добавим новую в начало
                history.remove(i);
                break;
            }
        }

        // Добавляем в начало списка
        history.add(0, new HistoryEntry(recipe));

        // Ограничиваем историю 50 записями
        if (history.size() > 50) {
            history = history.subList(0, 50);
        }

        saveHistory(history);
    }

    // Получить всю историю
    public List<HistoryEntry> getHistory() {
        String jsonHistory = sharedPreferences.getString(KEY_HISTORY, "[]");
        Type listType = new TypeToken<List<HistoryEntry>>(){}.getType();
        List<HistoryEntry> history = gson.fromJson(jsonHistory, listType);
        return history != null ? history : new ArrayList<>();
    }

    // Получить только рецепты (для совместимости с RecipeAdapter)
    public List<Recipe> getHistoryRecipes() {
        List<HistoryEntry> history = getHistory();
        List<Recipe> recipes = new ArrayList<>();
        for (HistoryEntry entry : history) {
            if (entry.getRecipe() != null) {
                recipes.add(entry.getRecipe());
            }
        }
        return recipes;
    }

    // Очистить историю
    public void clearHistory() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_HISTORY);
        editor.apply();
    }

    // Сохранить историю
    private void saveHistory(List<HistoryEntry> history) {
        String jsonHistory = gson.toJson(history);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_HISTORY, jsonHistory);
        editor.apply();
    }

    // Проверить, есть ли рецепт в истории
    public boolean isInHistory(int recipeId) {
        List<HistoryEntry> history = getHistory();
        for (HistoryEntry entry : history) {
            if (entry.getRecipe() != null && entry.getRecipe().getId() == recipeId) {
                return true;
            }
        }
        return false;
    }

    // Получить количество записей в истории
    public int getHistoryCount() {
        return getHistory().size();
    }

    // Получить рецепт из истории по ID
    public Recipe getRecipeFromHistory(int recipeId) {
        List<HistoryEntry> history = getHistory();
        for (HistoryEntry entry : history) {
            if (entry.getRecipe() != null && entry.getRecipe().getId() == recipeId) {
                return entry.getRecipe();
            }
        }
        return null;
    }

    // Удалить конкретный рецепт из истории
    public void removeFromHistory(int recipeId) {
        List<HistoryEntry> history = getHistory();
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).getRecipe() != null &&
                    history.get(i).getRecipe().getId() == recipeId) {
                history.remove(i);
                saveHistory(history);
                break;
            }
        }
    }
}