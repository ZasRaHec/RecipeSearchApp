package com.recipefinder.app.utils;

import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.models.Ingredient;
import java.util.ArrayList;
import java.util.List;

public class LocalRecipeManager {

    private static List<Recipe> allRecipes = null;

    public static List<Recipe> getAllRecipes() {
        if (allRecipes == null) {
            createAllRecipes();
        }
        return new ArrayList<>(allRecipes);
    }

    public static Recipe getRecipeById(int id) {
        for (Recipe recipe : getAllRecipes()) {
            if (recipe.getId() == id) {
                return recipe;
            }
        }
        return null;
    }

    public static List<Recipe> searchByIngredients(String ingredientsString) {
        if (ingredientsString == null || ingredientsString.trim().isEmpty()) {
            return getAllRecipes();
        }

        String[] searchIngredients = ingredientsString.toLowerCase().split(",");
        List<Recipe> filteredRecipes = new ArrayList<>();

        for (Recipe recipe : getAllRecipes()) {
            boolean hasMatchingIngredient = false;

            // Проверяем ингредиенты рецепта
            for (Ingredient ingredient : recipe.getIngredients()) {
                for (String searchIngredient : searchIngredients) {
                    if (ingredient.getName().toLowerCase().contains(searchIngredient.trim())) {
                        hasMatchingIngredient = true;
                        break;
                    }
                }
                if (hasMatchingIngredient) break;
            }

            if (hasMatchingIngredient) {
                filteredRecipes.add(recipe);
            }
        }

        return filteredRecipes;
    }

    public static List<Recipe> searchByDifficulty(String difficulty) {
        List<Recipe> filteredRecipes = new ArrayList<>();

        for (Recipe recipe : getAllRecipes()) {
            if (recipe.getDifficulty().equals(difficulty)) {
                filteredRecipes.add(recipe);
            }
        }

        return filteredRecipes;
    }

    public static List<Recipe> searchByMaxTime(int maxTime) {
        List<Recipe> filteredRecipes = new ArrayList<>();

        for (Recipe recipe : getAllRecipes()) {
            if (recipe.getCookingTime() <= maxTime) {
                filteredRecipes.add(recipe);
            }
        }

        return filteredRecipes;
    }

    private static void createAllRecipes() {
        allRecipes = new ArrayList<>();

        // Рецепт 1: Борщ
        Recipe borsch = new Recipe();
        borsch.setId(1);
        borsch.setTitle("Борщ классический");
        borsch.setDescription("Традиционный украинский борщ с говядиной");
        borsch.setInstructions("1. Сварить бульон из говядины (1 час)\n2. Обжарить лук и морковь\n3. Добавить натертую свеклу\n4. Добавить капусту\n5. Варить еще 30 минут\n6. Добавить зажарку и специи");
        borsch.setCookingTime(90);
        borsch.setDifficulty("medium");
        borsch.setImageUrl("https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800");

        // Добавляем ингредиенты для борща
        borsch.addIngredient(new Ingredient(1, "Говядина", "500", "г"));
        borsch.addIngredient(new Ingredient(2, "Свекла", "2", "шт"));
        borsch.addIngredient(new Ingredient(3, "Капуста", "200", "г"));
        borsch.addIngredient(new Ingredient(4, "Морковь", "1", "шт"));
        borsch.addIngredient(new Ingredient(5, "Лук", "1", "шт"));
        borsch.addIngredient(new Ingredient(6, "Картофель", "3", "шт"));
        borsch.addIngredient(new Ingredient(7, "Томатная паста", "2", "ст.л"));

        // Рецепт 2: Омлет
        Recipe omelet = new Recipe();
        omelet.setId(2);
        omelet.setTitle("Омлет с сыром");
        omelet.setDescription("Простой и быстрый завтрак");
        omelet.setInstructions("1. Взбить яйца с молоком\n2. Разогреть сковороду с маслом\n3. Вылить яичную смесь\n4. Когда низ схватится, добавить тертый сыр\n5. Сложить омлет пополам");
        omelet.setCookingTime(10);
        omelet.setDifficulty("easy");
        omelet.setImageUrl("https://example.com/omelet.jpg");

        omelet.addIngredient(new Ingredient(8, "Яйца", "3", "шт"));
        omelet.addIngredient(new Ingredient(9, "Сыр", "50", "г"));
        omelet.addIngredient(new Ingredient(10, "Молоко", "50", "мл"));
        omelet.addIngredient(new Ingredient(11, "Сливочное масло", "20", "г"));

        // Рецепт 3: Паста
        Recipe pasta = new Recipe();
        pasta.setId(3);
        pasta.setTitle("Паста Карбонара");
        pasta.setDescription("Классическая итальянская паста");
        pasta.setInstructions("1. Отварить спагетти до состояния аль денте\n2. Обжарить бекон до хрустящего состояния\n3. Взбить яйца с сыром\n4. Смешать горячую пасту с беконом\n5. Добавить яичную смесь, быстро перемешать");
        pasta.setCookingTime(25);
        pasta.setDifficulty("medium");
        pasta.setImageUrl("https://example.com/pasta.jpg");

        pasta.addIngredient(new Ingredient(12, "Спагетти", "400", "г"));
        pasta.addIngredient(new Ingredient(13, "Бекон", "150", "г"));
        pasta.addIngredient(new Ingredient(8, "Яйца", "2", "шт"));
        pasta.addIngredient(new Ingredient(14, "Пармезан", "100", "г"));
        pasta.addIngredient(new Ingredient(15, "Черный перец", "1", "щепотка"));

        // Рецепт 4: Салат Цезарь
        Recipe caesar = new Recipe();
        caesar.setId(4);
        caesar.setTitle("Салат Цезарь");
        caesar.setDescription("Популярный салат с курицей и сухариками");
        caesar.setInstructions("1. Обжарить куриную грудку\n2. Приготовить сухарики\n3. Смешать салатные листья\n4. Добавить соус Цезарь\n5. Посыпать пармезаном");
        caesar.setCookingTime(20);
        caesar.setDifficulty("easy");
        caesar.setImageUrl("https://example.com/caesar.jpg");

        caesar.addIngredient(new Ingredient(16, "Куриная грудка", "200", "г"));
        caesar.addIngredient(new Ingredient(17, "Салат айсберг", "1", "кочан"));
        caesar.addIngredient(new Ingredient(18, "Белый хлеб", "100", "г"));
        caesar.addIngredient(new Ingredient(14, "Пармезан", "50", "г"));
        caesar.addIngredient(new Ingredient(19, "Соус Цезарь", "3", "ст.л"));

        // Рецепт 5: Блины
        Recipe pancakes = new Recipe();
        pancakes.setId(5);
        pancakes.setTitle("Блины тонкие");
        pancakes.setDescription("Классические русские блины");
        pancakes.setInstructions("1. Смешать муку с солью и сахаром\n2. Добавить яйца и перемешать\n3. Постепенно влить молоко\n4. Добавить растительное масло\n5. Жарить на разогретой сковороде");
        pancakes.setCookingTime(30);
        pancakes.setDifficulty("easy");
        pancakes.setImageUrl("https://example.com/pancakes.jpg");

        pancakes.addIngredient(new Ingredient(20, "Мука", "250", "г"));
        pancakes.addIngredient(new Ingredient(8, "Яйца", "2", "шт"));
        pancakes.addIngredient(new Ingredient(10, "Молоко", "500", "мл"));
        pancakes.addIngredient(new Ingredient(21, "Сахар", "2", "ст.л"));
        pancakes.addIngredient(new Ingredient(22, "Соль", "1", "щепотка"));
        pancakes.addIngredient(new Ingredient(23, "Растительное масло", "2", "ст.л"));

        // Рецепт 6: Плов
        Recipe plov = new Recipe();
        plov.setId(6);
        plov.setTitle("Плов с бараниной");
        plov.setDescription("Узбекский плов в казане");
        plov.setInstructions("1. Разогреть масло в казане\n2. Обжарить мясо\n3. Добавить лук и морковь\n4. Добавить рис и специи\n5. Залить водой и тушить 40 минут");
        plov.setCookingTime(80);
        plov.setDifficulty("hard");
        plov.setImageUrl("https://example.com/plov.jpg");

        plov.addIngredient(new Ingredient(24, "Баранина", "600", "г"));
        plov.addIngredient(new Ingredient(25, "Рис", "400", "г"));
        plov.addIngredient(new Ingredient(4, "Морковь", "3", "шт"));
        plov.addIngredient(new Ingredient(5, "Лук", "2", "шт"));
        plov.addIngredient(new Ingredient(26, "Растительное масло", "100", "мл"));
        plov.addIngredient(new Ingredient(27, "Специи для плова", "1", "пакет"));

        // Добавляем все рецепты в список
        allRecipes.add(borsch);
        allRecipes.add(omelet);
        allRecipes.add(pasta);
        allRecipes.add(caesar);
        allRecipes.add(pancakes);
        allRecipes.add(plov);
    }
}