package com.recipefinder.app.utils;

import android.content.Context;
import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.models.Ingredient;
import java.util.ArrayList;
import java.util.List;

public class LocalDataManager {

    private static List<Recipe> allRecipes = null;

    public static List<Recipe> getAllRecipes() {
        if (allRecipes == null) {
            createTestRecipes();
        }
        return allRecipes;
    }

    public static List<Recipe> searchRecipesByIngredients(String ingredients) {
        String[] searchIngredients = ingredients.toLowerCase().split(",");
        List<Recipe> filteredRecipes = new ArrayList<>();

        for (Recipe recipe : getAllRecipes()) {
            boolean hasMatchingIngredient = false;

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

    public static Recipe getRecipeById(int id) {
        for (Recipe recipe : getAllRecipes()) {
            if (recipe.getId() == id) {
                return recipe;
            }
        }
        return null;
    }

    private static void createTestRecipes() {
        allRecipes = new ArrayList<>();

        // Рецепт 1: Борщ
        Recipe borsch = createBorschRecipe();
        allRecipes.add(borsch);

        // Рецепт 2: Плов
        Recipe plov = createPlovRecipe();
        allRecipes.add(plov);

        // Рецепт 3: Карбонара
        Recipe carbonara = createCarbonaraRecipe();
        allRecipes.add(carbonara);

        // Рецепт 4: Салат Цезарь
        Recipe caesar = createCaesarSalad();
        allRecipes.add(caesar);

        // Рецепт 5: Омлет
        Recipe omelet = createOmeletRecipe();
        allRecipes.add(omelet);
    }

    private static Recipe createBorschRecipe() {
        Recipe recipe = new Recipe(1, "Борщ с мясом",
                "Традиционный украинский борщ с говядиной и овощами. Насыщенный и ароматный.",
                "1. Сварите бульон из говядины на кости в течение 2 часов.\n" +
                        "2. Нарежьте овощи: свеклу соломкой, капусту шашками, морковь и лук кубиками.\n" +
                        "3. Обжарьте свеклу с томатной пастой на сковороде 10 минут.\n" +
                        "4. В бульон добавьте картофель, варите 10 минут.\n" +
                        "5. Добавьте капусту, варите еще 10 минут.\n" +
                        "6. Добавьте обжаренную свеклу и остальные овощи.\n" +
                        "7. Варите 15 минут, добавьте специи по вкусу.\n" +
                        "8. Подавайте со сметаной и зеленью.",
                90, "medium", null);

        recipe.addIngredient(new Ingredient("Говядина на кости", "600", "г"));
        recipe.addIngredient(new Ingredient("Свекла", "2", "шт"));
        recipe.addIngredient(new Ingredient("Капуста белокочанная", "300", "г"));
        recipe.addIngredient(new Ingredient("Картофель", "3", "шт"));
        recipe.addIngredient(new Ingredient("Морковь", "1", "шт"));
        recipe.addIngredient(new Ingredient("Лук репчатый", "1", "шт"));
        recipe.addIngredient(new Ingredient("Томатная паста", "2", "ст.л."));

        return recipe;
    }

    private static Recipe createPlovRecipe() {
        Recipe recipe = new Recipe(2, "Плов с курицей",
                "Ароматный плов с куриным мясом и специями. Простое и сытное блюдо.",
                "1. Нарежьте курицу кусочками и обжарьте до золотистой корочки.\n" +
                        "2. Добавьте нарезанный лук и морковь, жарьте 5 минут.\n" +
                        "3. Добавьте промытый рис и специи.\n" +
                        "4. Залейте горячим бульоном в пропорции 1:2.\n" +
                        "5. Доведите до кипения, убавьте огонь.\n" +
                        "6. Тушите под крышкой 20 минут.\n" +
                        "7. Дайте настояться 10 минут перед подачей.",
                60, "easy", null);

        recipe.addIngredient(new Ingredient("Курица", "800", "г"));
        recipe.addIngredient(new Ingredient("Рис", "400", "г"));
        recipe.addIngredient(new Ingredient("Морковь", "2", "шт"));
        recipe.addIngredient(new Ingredient("Лук репчатый", "2", "шт"));

        return recipe;
    }

    private static Recipe createCarbonaraRecipe() {
        Recipe recipe = new Recipe(3, "Паста Карбонара",
                "Классическая итальянская паста с беконом, яйцами и сыром пармезан.",
                "1. Отварите спагетти до состояния аль денте.\n" +
                        "2. Обжарьте бекон до хрустящей корочки.\n" +
                        "3. Взбейте яйца с тертым пармезаном.\n" +
                        "4. Слейте воду с пасты, оставив немного.\n" +
                        "5. Смешайте горячую пасту с беконом.\n" +
                        "6. Быстро добавьте яичную смесь, постоянно помешивая.\n" +
                        "7. Приправьте черным перцем и подавайте немедленно.",
                25, "medium", null);

        recipe.addIngredient(new Ingredient("Спагетти", "400", "г"));
        recipe.addIngredient(new Ingredient("Бекон", "200", "г"));
        recipe.addIngredient(new Ingredient("Яйца", "3", "шт"));
        recipe.addIngredient(new Ingredient("Сыр пармезан", "100", "г"));

        return recipe;
    }

    private static Recipe createCaesarSalad() {
        Recipe recipe = new Recipe(4, "Салат Цезарь",
                "Классический салат с курицей, сыром пармезан и хрустящими гренками.",
                "1. Обжарьте куриную грудку до готовности и нарежьте полосками.\n" +
                        "2. Приготовьте гренки из белого хлеба.\n" +
                        "3. Листья салата порвите руками.\n" +
                        "4. Смешайте майонез с чесноком для заправки.\n" +
                        "5. Соберите салат: листья, курица, гренки, сыр.\n" +
                        "6. Заправьте соусом перед подачей.",
                20, "easy", null);

        recipe.addIngredient(new Ingredient("Куриная грудка", "300", "г"));
        recipe.addIngredient(new Ingredient("Салат римский", "1", "кочан"));
        recipe.addIngredient(new Ingredient("Хлеб белый", "100", "г"));
        recipe.addIngredient(new Ingredient("Сыр пармезан", "50", "г"));
        recipe.addIngredient(new Ingredient("Майонез", "3", "ст.л."));
        recipe.addIngredient(new Ingredient("Чеснок", "2", "зубчика"));

        return recipe;
    }

    private static Recipe createOmeletRecipe() {
        Recipe recipe = new Recipe(5, "Омлет с травами",
                "Нежный омлет с зеленью - простой и вкусный завтрак.",
                "1. Взбейте яйца с молоком и солью.\n" +
                        "2. Мелко нарежьте зелень.\n" +
                        "3. Разогрейте сковороду с маслом.\n" +
                        "4. Влейте яичную смесь и готовьте на среднем огне.\n" +
                        "5. Добавьте зелень когда омлет почти готов.\n" +
                        "6. Сложите пополам и подавайте горячим.",
                10, "easy", null);

        recipe.addIngredient(new Ingredient("Яйца", "4", "шт"));
        recipe.addIngredient(new Ingredient("Молоко", "50", "мл"));
        recipe.addIngredient(new Ingredient("Зелень", "1", "пучок"));
        recipe.addIngredient(new Ingredient("Масло сливочное", "20", "г"));

        return recipe;
    }
}