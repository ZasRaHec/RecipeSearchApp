package com.recipefinder.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.recipefinder.app.models.Recipe;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RecipeHistoryManager {
    private static final String PREFS_NAME = "RecipeAppPrefs";
    private static final String KEY_HISTORY = "recipe_history";
    private static final int MAX_HISTORY_SIZE = 50;

    public static void addToHistory(Context context, int recipeId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        try {
            String historyJson = prefs.getString(KEY_HISTORY, "[]");
            JSONArray historyArray = new JSONArray(historyJson);

            JSONObject newEntry = new JSONObject();
            newEntry.put("recipe_id", recipeId);
            newEntry.put("timestamp", System.currentTimeMillis());

            // Удалить предыдущую запись этого рецепта
            for (int i = 0; i < historyArray.length(); i++) {
                JSONObject entry = historyArray.getJSONObject(i);
                if (entry.getInt("recipe_id") == recipeId) {
                    historyArray.remove(i);
                    break;
                }
            }

            // Добавить в начало
            JSONArray newArray = new JSONArray();
            newArray.put(newEntry);
            for (int i = 0; i < historyArray.length() && i < MAX_HISTORY_SIZE - 1; i++) {
                newArray.put(historyArray.get(i));
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_HISTORY, newArray.toString());
            editor.apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static List<Recipe> getHistory(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        List<Recipe> historyRecipes = new ArrayList<>();

        try {
            String historyJson = prefs.getString(KEY_HISTORY, "[]");
            JSONArray historyArray = new JSONArray(historyJson);

            for (int i = 0; i < historyArray.length(); i++) {
                JSONObject entry = historyArray.getJSONObject(i);
                int recipeId = entry.getInt("recipe_id");

                Recipe recipe = LocalRecipeManager.getRecipeById(recipeId);
                if (recipe != null) {
                    historyRecipes.add(recipe);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return historyRecipes;
    }

    public static void clearHistory(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_HISTORY);
        editor.apply();
    }

    public static int getHistoryCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            String historyJson = prefs.getString(KEY_HISTORY, "[]");
            JSONArray historyArray = new JSONArray(historyJson);
            return historyArray.length();
        } catch (JSONException e) {
            e.printStackTrace();
            return 0;
        }
    }
}