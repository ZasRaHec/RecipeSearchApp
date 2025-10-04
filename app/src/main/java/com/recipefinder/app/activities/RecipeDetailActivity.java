package com.recipefinder.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recipefinder.app.R;
import com.recipefinder.app.adapters.IngredientAdapter;
import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.models.Ingredient;
import com.recipefinder.app.utils.FavoriteManager;
import com.recipefinder.app.utils.LocalRecipeManager;
import com.recipefinder.app.utils.RecipeHistoryManager;

import java.util.List;

public class RecipeDetailActivity extends AppCompatActivity {

    // UI элементы
    private ImageView imageViewRecipe;
    private TextView textViewTitle;
    private TextView textViewDescription;
    private TextView textViewCookingTime;
    private TextView textViewDifficulty;
    private TextView textViewInstructions;
    private RecyclerView recyclerViewIngredients;
    private Button buttonFavorite;
    private Button buttonCooked;
    private Button buttonShare;

    // Данные
    private Recipe currentRecipe;
    private FavoriteManager favoriteManager;
    private IngredientAdapter ingredientAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Инициализация менеджеров
        favoriteManager = new FavoriteManager(this);

        // Инициализация UI
        initializeViews();
        setupToolbar();

        // Получить ID рецепта из Intent
        int recipeId = getIntent().getIntExtra("recipe_id", -1);

        if (recipeId != -1) {
            loadRecipeDetails(recipeId);
        } else {
            showError("Ошибка загрузки рецепта");
            finish();
        }
    }

    private void initializeViews() {
        imageViewRecipe = findViewById(R.id.imageViewRecipe);
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewDescription = findViewById(R.id.textViewDescription);
        textViewCookingTime = findViewById(R.id.textViewCookingTime);
        textViewDifficulty = findViewById(R.id.textViewDifficulty);
        textViewInstructions = findViewById(R.id.textViewInstructions);
        recyclerViewIngredients = findViewById(R.id.recyclerViewIngredients);
        buttonFavorite = findViewById(R.id.buttonFavorite);
        buttonCooked = findViewById(R.id.buttonCooked);
        buttonShare = findViewById(R.id.buttonShare);

        // Настройка RecyclerView для ингредиентов
        recyclerViewIngredients.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewIngredients.setNestedScrollingEnabled(false);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Рецепт");
        }
    }

    private void loadRecipeDetails(int recipeId) {
        currentRecipe = LocalRecipeManager.getRecipeById(recipeId);

        if (currentRecipe != null) {
            displayRecipeDetails();
            setupButtons();
        } else {
            showError("Рецепт не найден");
            finish();
        }
    }

    private void displayRecipeDetails() {
        // Установить основную информацию
        textViewTitle.setText(currentRecipe.getTitle());
        textViewDescription.setText(currentRecipe.getDescription());
        textViewCookingTime.setText("🕐 " + currentRecipe.getCookingTimeText());

        // Установить сложность с цветом
        setDifficultyWithColor(currentRecipe.getDifficulty());

        // Установить инструкции
        String instructions = currentRecipe.getInstructions();
        if (instructions != null && !instructions.isEmpty()) {
            textViewInstructions.setText(instructions);
        } else {
            textViewInstructions.setText("Инструкции не указаны");
        }

        // Настроить список ингредиентов
        setupIngredientsRecyclerView();

        // Установить изображение (пока заглушка)
        imageViewRecipe.setImageResource(R.drawable.ic_recipe_placeholder);

        // Обновить заголовок
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(currentRecipe.getTitle());
        }
    }

    private void setDifficultyWithColor(String difficulty) {
        String difficultyText;
        int colorResId;

        switch (difficulty.toLowerCase()) {
            case "easy":
                difficultyText = "🟢 Легко";
                colorResId = R.color.difficulty_easy;
                break;
            case "medium":
                difficultyText = "🟡 Средне";
                colorResId = R.color.difficulty_medium;
                break;
            case "hard":
                difficultyText = "🔴 Сложно";
                colorResId = R.color.difficulty_hard;
                break;
            default:
                difficultyText = "⚪ " + difficulty;
                colorResId = R.color.text_secondary;
                break;
        }

        textViewDifficulty.setText(difficultyText);
        textViewDifficulty.setTextColor(ContextCompat.getColor(this, colorResId));
    }

    private void setupIngredientsRecyclerView() {
        List<Ingredient> ingredients = currentRecipe.getIngredients();

        if (ingredients != null && !ingredients.isEmpty()) {
            ingredientAdapter = new IngredientAdapter(ingredients);
            recyclerViewIngredients.setAdapter(ingredientAdapter);
        } else {
            recyclerViewIngredients.setVisibility(View.GONE);
        }
    }

    private void setupButtons() {
        // Кнопка избранного
        updateFavoriteButton();
        buttonFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFavorite();
            }
        });

        // Кнопка "Приготовил"
        buttonCooked.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                markAsCooked();
            }
        });

        // Кнопка "Поделиться"
        buttonShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareRecipe();
            }
        });
    }

    private void updateFavoriteButton() {
        if (currentRecipe != null) {
            boolean isFavorite = favoriteManager.isFavorite(currentRecipe.getId());

            if (isFavorite) {
                buttonFavorite.setText("❤️ Избранное");
                buttonFavorite.setBackgroundTintList(
                        ContextCompat.getColorStateList(this, R.color.favorite_color)
                );
            } else {
                buttonFavorite.setText("🤍 В избранное");
                buttonFavorite.setBackgroundTintList(
                        ContextCompat.getColorStateList(this, R.color.text_secondary)
                );
            }
        }
    }

    private void toggleFavorite() {
        if (currentRecipe != null) {
            favoriteManager.toggleFavorite(currentRecipe.getId());
            updateFavoriteButton();

            boolean isFavorite = favoriteManager.isFavorite(currentRecipe.getId());
            String message = isFavorite ?
                    "Добавлено в избранное" :
                    "Удалено из избранного";

            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private void markAsCooked() {
        if (currentRecipe != null) {
            // Добавить в историю как приготовленный рецепт
            RecipeHistoryManager.addToHistory(this, currentRecipe.getId());

            // Показать сообщение
            Toast.makeText(this, "Рецепт добавлен в историю приготовленных блюд!",
                    Toast.LENGTH_SHORT).show();

            // Анимация кнопки
            buttonCooked.setText("✅ Приготовлено!");
            buttonCooked.setEnabled(false);
            buttonCooked.setBackgroundTintList(
                    ContextCompat.getColorStateList(this, R.color.success_color)
            );

            // Восстановить кнопку через 2 секунды
            buttonCooked.postDelayed(new Runnable() {
                @Override
                public void run() {
                    buttonCooked.setText("👨‍🍳 Приготовил");
                    buttonCooked.setEnabled(true);
                    buttonCooked.setBackgroundTintList(
                            ContextCompat.getColorStateList(RecipeDetailActivity.this, R.color.colorPrimary)
                    );
                }
            }, 2000);
        }
    }

    private void shareRecipe() {
        if (currentRecipe != null) {
            StringBuilder shareText = new StringBuilder();
            shareText.append("🍳 ").append(currentRecipe.getTitle()).append("\n\n");
            shareText.append("📝 ").append(currentRecipe.getDescription()).append("\n\n");
            shareText.append("⏰ Время приготовления: ").append(currentRecipe.getCookingTimeText()).append("\n");
            shareText.append("📊 Сложность: ").append(currentRecipe.getDifficulty()).append("\n\n");

            shareText.append("🥘 Ингредиенты:\n");
            for (Ingredient ingredient : currentRecipe.getIngredients()) {
                shareText.append("• ").append(ingredient.getDisplayText()).append("\n");
            }

            shareText.append("\n📋 Инструкции:\n").append(currentRecipe.getInstructions());
            shareText.append("\n\n📱 Поделилось из приложения RecipeFinder");

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Рецепт: " + currentRecipe.getTitle());

            startActivity(Intent.createChooser(shareIntent, "Поделиться рецептом"));
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Обновить состояние кнопки избранного при возврате на экран
        if (currentRecipe != null) {
            updateFavoriteButton();
        }
    }
}