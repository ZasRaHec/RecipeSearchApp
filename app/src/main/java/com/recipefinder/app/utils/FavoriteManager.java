package com.recipefinder.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.recipefinder.app.models.Recipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteManager {
    private static final String PREFS_NAME = "RecipeAppPrefs";
    private static final String KEY_FAVORITES = "favorite_recipes";

    private SharedPreferences sharedPreferences;

    public FavoriteManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Остальные методы остаются такими же...
    public void toggleFavorite(int recipeId) {
        Set<String> favorites = getFavoriteIds();
        String idStr = String.valueOf(recipeId);

        Set<String> newFavorites = new HashSet<>(favorites);
        if (favorites.contains(idStr)) {
            newFavorites.remove(idStr);
        } else {
            newFavorites.add(idStr);
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(KEY_FAVORITES, newFavorites);
        editor.apply();
    }

    public boolean isFavorite(int recipeId) {
        return getFavoriteIds().contains(String.valueOf(recipeId));
    }

    public List<Recipe> getFavoriteRecipes() {
        Set<String> favoriteIds = getFavoriteIds();
        List<Recipe> favoriteRecipes = new ArrayList<>();

        for (String idStr : favoriteIds) {
            try {
                int id = Integer.parseInt(idStr);
                Recipe recipe = LocalRecipeManager.getRecipeById(id);
                if (recipe != null) {
                    favoriteRecipes.add(recipe);
                }
            } catch (NumberFormatException e) {
                // Игнорируем неверные ID
            }
        }

        return favoriteRecipes;
    }

    public int getFavoriteCount() {
        return getFavoriteIds().size();
    }

    public void clearFavorites() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_FAVORITES);
        editor.apply();
    }

    private Set<String> getFavoriteIds() {
        return sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>());
    }
}