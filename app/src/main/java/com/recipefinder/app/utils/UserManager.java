package com.recipefinder.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.recipefinder.app.models.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserManager {

    private static final String PREFS_NAME = "RecipeFinderUsers";
    private static final String KEY_USERS = "users_list";

    private SharedPreferences sharedPreferences;
    private Context context;

    public UserManager(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        createDefaultUser();
    }

    private void createDefaultUser() {
        List<User> users = getAllUsers();
        boolean testUserExists = false;
        for (User user : users) {
            if (user.getUsername().equals("test")) {
                testUserExists = true;
                break;
            }
        }

        if (!testUserExists && users.isEmpty()) {
            User testUser = new User(1, "test", "test@example.com", generateToken());
            testUser.setPassword("123");
            users.add(testUser);
            saveAllUsers(users);
        }
    }

    public boolean register(String username, String email, String password) {
        List<User> users = getAllUsers();

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return false;
            }
        }

        int newId = users.size() + 1;
        String token = generateToken();
        User newUser = new User(newId, username, email, token);
        newUser.setPassword(password);

        users.add(newUser);
        saveAllUsers(users);

        return true;
    }

    public User login(String username, String password) {
        List<User> users = getAllUsers();

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username) &&
                    user.getPassword() != null &&
                    user.getPassword().equals(password)) {
                return user;
            }
        }

        return null;
    }

    private List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        try {
            String usersJson = sharedPreferences.getString(KEY_USERS, "[]");
            JSONArray jsonArray = new JSONArray(usersJson);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);

                int id = jsonObject.getInt("id");
                String username = jsonObject.getString("username");
                String email = jsonObject.getString("email");
                String token = jsonObject.getString("token");
                String password = jsonObject.optString("password", "");

                User user = new User(id, username, email, token);
                user.setPassword(password);
                users.add(user);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return users;
    }

    private void saveAllUsers(List<User> users) {
        try {
            JSONArray jsonArray = new JSONArray();

            for (User user : users) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", user.getId());
                jsonObject.put("username", user.getUsername());
                jsonObject.put("email", user.getEmail());
                jsonObject.put("token", user.getToken());
                jsonObject.put("password", user.getPassword());

                jsonArray.put(jsonObject);
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_USERS, jsonArray.toString());
            editor.apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private String generateToken() {
        return "token_" + UUID.randomUUID().toString();
    }

    public User getUserByUsername(String username) {
        List<User> users = getAllUsers();

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }

    public int getUserCount() {
        return getAllUsers().size();
    }
}