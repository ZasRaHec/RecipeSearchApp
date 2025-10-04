package com.recipefinder.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.recipefinder.app.models.User;

public class SessionManager {
    private static final String PREFS_NAME = "RecipeFinderPrefs";
    private static final String KEY_USER_TOKEN = "user_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Сохранение данных пользователя
    public void saveUserSession(User user, String token) {
        editor.putString(KEY_USER_TOKEN, token);
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // Проверка авторизации
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Получение токена
    public String getToken() {
        return sharedPreferences.getString(KEY_USER_TOKEN, null);
    }

    // Получение текущего пользователя
    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(sharedPreferences.getInt(KEY_USER_ID, -1));
        user.setUsername(sharedPreferences.getString(KEY_USERNAME, ""));
        user.setEmail(sharedPreferences.getString(KEY_EMAIL, ""));
        user.setToken(getToken());
        return user;
    }

    // Выход из системы
    public void logout() {
        editor.clear();
        editor.apply();
    }

    // Получение заголовка авторизации для API
    public String getAuthHeader() {
        String token = getToken();
        if (token != null) {
            return "Bearer " + token;
        }
        return null;
    }
}