package com.recipefinder.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recipefinder.app.R;
import com.recipefinder.app.adapters.RecipeAdapter;
import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.utils.FavoriteManager;
import com.recipefinder.app.utils.LocalRecipeManager;
import com.recipefinder.app.utils.RecipeHistoryManager;

import java.util.ArrayList;
import java.util.List;

public class RecipeListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private List<Recipe> recipes;
    private ProgressBar progressBar;
    private String searchType;
    private String ingredientsString;
    private FavoriteManager favoriteManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        // Инициализация менеджеров
        favoriteManager = new FavoriteManager(this);

        // Получить параметры поиска
        Intent intent = getIntent();
        searchType = intent.getStringExtra("search_type");
        ingredientsString = intent.getStringExtra("ingredients");

        // Настройка UI
        setupViews();
        setupRecyclerView();

        // Загрузить рецепты
        loadRecipes();
    }

    private void setupViews() {
        // Настройка toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        progressBar = findViewById(R.id.progressBar);

        // Настройка заголовка
        if (getSupportActionBar() != null) {
            if ("by_ingredients".equals(searchType)) {
                getSupportActionBar().setTitle("Рецепты по ингредиентам");
                getSupportActionBar().setSubtitle("Ингредиенты: " + ingredientsString);
            } else if ("favorites".equals(searchType)) {
                getSupportActionBar().setTitle("Избранные рецепты");
            } else if ("history".equals(searchType)) {
                getSupportActionBar().setTitle("История просмотров");
            } else {
                getSupportActionBar().setTitle("Все рецепты");
            }
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerView);

        recipes = new ArrayList<>();
        adapter = new RecipeAdapter(recipes, favoriteManager);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Обработчик кликов
        adapter.setOnItemClickListener(new RecipeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Recipe recipe) {
                // Добавить в историю при просмотре
                RecipeHistoryManager.addToHistory(RecipeListActivity.this, recipe.getId());

                // Открыть детальный просмотр
                Intent intent = new Intent(RecipeListActivity.this, RecipeDetailActivity.class);
                intent.putExtra("recipe_id", recipe.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Recipe recipe) {
                // Показать тост
                boolean isFavorite = favoriteManager.isFavorite(recipe.getId());
                String message = isFavorite ?
                        "Добавлено в избранное" :
                        "Удалено из избранного";
                Toast.makeText(RecipeListActivity.this, message, Toast.LENGTH_SHORT).show();

                // Обновить список избранного если мы на экране избранного
                if ("favorites".equals(searchType) && !isFavorite) {
                    // Удалить из списка если убрали из избранного
                    recipes.remove(recipe);
                    adapter.notifyDataSetChanged();

                    if (recipes.isEmpty()) {
                        showEmptyMessage();
                    }
                }
            }
        });
    }

    private void loadRecipes() {
        progressBar.setVisibility(View.VISIBLE);
        createTestRecipes();
    }

    private void createTestRecipes() {
        List<Recipe> allRecipes;

        // Определяем какие рецепты загружать в зависимости от типа поиска
        if ("by_ingredients".equals(searchType) && ingredientsString != null) {
            allRecipes = LocalRecipeManager.searchByIngredients(ingredientsString);
        } else if ("favorites".equals(searchType)) {
            allRecipes = favoriteManager.getFavoriteRecipes();
        } else if ("history".equals(searchType)) {
            allRecipes = RecipeHistoryManager.getHistory(this);
        } else if ("difficulty".equals(searchType)) {
            String difficulty = getIntent().getStringExtra("difficulty");
            allRecipes = LocalRecipeManager.searchByDifficulty(difficulty);
        } else if ("max_time".equals(searchType)) {
            int maxTime = getIntent().getIntExtra("max_time", 60);
            allRecipes = LocalRecipeManager.searchByMaxTime(maxTime);
        } else {
            allRecipes = LocalRecipeManager.getAllRecipes();
        }

        // Симуляция загрузки
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                recipes.clear();
                recipes.addAll(allRecipes);
                adapter.notifyDataSetChanged();

                // Скрыть прогресс бар
                progressBar.setVisibility(View.GONE);

                if (recipes.isEmpty()) {
                    showEmptyMessage();
                }
            }
        }, 1000); // 1 секунда задержки для симуляции загрузки
    }

    private void showEmptyMessage() {
        String message;

        switch (searchType != null ? searchType : "") {
            case "by_ingredients":
                message = "Рецепты с данными ингредиентами не найдены";
                break;
            case "favorites":
                message = "У вас пока нет избранных рецептов";
                break;
            case "history":
                message = "История просмотров пуста";
                break;
            case "difficulty":
                message = "Рецепты с такой сложностью не найдены";
                break;
            case "max_time":
                message = "Рецепты с таким временем приготовления не найдены";
                break;
            default:
                message = "Рецепты не найдены";
                break;
        }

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

        // Обновить список при возврате на экран
        if (adapter != null) {
            // Перезагрузить данные для динамических списков
            if ("favorites".equals(searchType) || "history".equals(searchType)) {
                loadRecipes();
            } else {
                // Просто обновить отображение избранного
                adapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Сохранить состояние если нужно
        if (progressBar != null && progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
        }
    }

    /**
     * Метод для обновления списка рецептов извне
     */
    public void refreshRecipes() {
        if (recipes != null && adapter != null) {
            loadRecipes();
        }
    }

    /**
     * Получить количество рецептов в текущем списке
     */
    public int getRecipesCount() {
        return recipes != null ? recipes.size() : 0;
    }

    /**
     * Проверить, загружены ли рецепты
     */
    public boolean isLoading() {
        return progressBar != null && progressBar.getVisibility() == View.VISIBLE;
    }
}