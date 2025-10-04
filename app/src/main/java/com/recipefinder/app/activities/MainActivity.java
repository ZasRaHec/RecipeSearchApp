package com.recipefinder.app.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.recipefinder.app.R;
import com.recipefinder.app.models.User;
import com.recipefinder.app.utils.FavoriteManager;
import com.recipefinder.app.utils.LocalRecipeManager;
import com.recipefinder.app.utils.RecipeHistoryManager;
import com.recipefinder.app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private FavoriteManager favoriteManager;

    // UI элементы
    private TextView textViewWelcome;
    private TextView textViewStats;
    private TextInputEditText editTextIngredient;
    private TextInputLayout textInputLayoutIngredient;
    private ChipGroup chipGroupIngredients;
    private ChipGroup chipGroupPopular;
    private Button buttonSearchRecipes, buttonAllRecipes;
    private CardView cardViewHistory, cardViewFavorites;
    private TextView textViewHistoryCount, textViewFavoritesCount;

    private List<String> selectedIngredients;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        favoriteManager = new FavoriteManager(this);
        selectedIngredients = new ArrayList<>();

        // Проверка авторизации
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        // Инициализация UI
        initializeViews();
        setupToolbar();
        setupWelcomeMessage();
        setupIngredientInput();
        setupButtons();
        setupPopularIngredients();
        setupQuickAccessCards();
        updateStats();
    }

    private void initializeViews() {
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewStats = findViewById(R.id.textViewStats);
        editTextIngredient = findViewById(R.id.editTextIngredient);
        textInputLayoutIngredient = findViewById(R.id.textInputLayoutIngredient);
        chipGroupIngredients = findViewById(R.id.chipGroupIngredients);
        chipGroupPopular = findViewById(R.id.chipGroupPopular);
        buttonSearchRecipes = findViewById(R.id.buttonSearchRecipes);
        buttonAllRecipes = findViewById(R.id.buttonAllRecipes);
        cardViewHistory = findViewById(R.id.cardViewHistory);
        cardViewFavorites = findViewById(R.id.cardViewFavorites);
        textViewHistoryCount = findViewById(R.id.textViewHistoryCount);
        textViewFavoritesCount = findViewById(R.id.textViewFavoritesCount);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("RecipeFinder");
        }
    }

    private void setupWelcomeMessage() {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getUsername() != null) {
            String welcomeText = "Привет, " + currentUser.getUsername() + "! 👋";
            textViewWelcome.setText(welcomeText);
        } else {
            textViewWelcome.setText("Привет! 👋");
        }
    }

    private void setupIngredientInput() {
        // Обработчик Enter на клавиатуре
        editTextIngredient.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    addIngredientChip();
                    return true;
                }
                return false;
            }
        });

        // Кнопка добавления
        textInputLayoutIngredient.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addIngredientChip();
            }
        });
    }

    private void addIngredientChip() {
        String ingredient = editTextIngredient.getText().toString().trim();

        if (ingredient.isEmpty()) {
            editTextIngredient.setError("Введите ингредиент");
            return;
        }

        // Проверка на дубликаты
        if (selectedIngredients.contains(ingredient.toLowerCase())) {
            Toast.makeText(this, "Этот ингредиент уже добавлен", Toast.LENGTH_SHORT).show();
            editTextIngredient.setText("");
            return;
        }

        // Добавить ингредиент
        selectedIngredients.add(ingredient);
        createIngredientChip(ingredient);

        // Очистить поле
        editTextIngredient.setText("");
        editTextIngredient.setError(null);
    }

    private void createIngredientChip(String ingredient) {
        Chip chip = new Chip(this);
        chip.setText(ingredient);
        chip.setCloseIconVisible(true);
        chip.setCheckable(false);

        chip.setOnCloseIconClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chipGroupIngredients.removeView(chip);
                selectedIngredients.remove(ingredient);
            }
        });

        chipGroupIngredients.addView(chip);
    }

    private void setupPopularIngredients() {
        String[] popularIngredients = {
                "Курица", "Картофель", "Морковь", "Лук",
                "Яйца", "Молоко", "Сыр", "Помидоры",
                "Огурцы", "Мука", "Сахар", "Мясо"
        };

        for (String ingredient : popularIngredients) {
            Chip chip = new Chip(this);
            chip.setText(ingredient);
            chip.setCheckable(false);
            chip.setChipBackgroundColorResource(android.R.color.transparent);
            chip.setChipStrokeColorResource(R.color.colorPrimary);
            chip.setChipStrokeWidth(2f);

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!selectedIngredients.contains(ingredient.toLowerCase())) {
                        selectedIngredients.add(ingredient);
                        createIngredientChip(ingredient);
                    }
                }
            });

            chipGroupPopular.addView(chip);
        }
    }

    private void setupButtons() {
        // Поиск по ингредиентам
        buttonSearchRecipes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchRecipesByIngredients();
            }
        });

        // Все рецепты
        buttonAllRecipes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAllRecipes();
            }
        });
    }

    private void setupQuickAccessCards() {
        // Карточка истории
        cardViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHistory();
            }
        });

        // Карточка избранного
        cardViewFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFavorites();
            }
        });
    }

    private void updateStats() {
        // Обновить статистику
        int totalRecipes = LocalRecipeManager.getAllRecipes().size();
        int historyCount = RecipeHistoryManager.getHistoryCount(this);
        int favoritesCount = favoriteManager.getFavoriteCount();

        String statsText = "📊 " + totalRecipes + " рецептов в базе";
        textViewStats.setText(statsText);

        // Обновить счетчики на карточках
        textViewHistoryCount.setText(String.valueOf(historyCount));
        textViewFavoritesCount.setText(String.valueOf(favoritesCount));
    }

    private void searchRecipesByIngredients() {
        if (selectedIngredients.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы один ингредиент", Toast.LENGTH_SHORT).show();
            return;
        }

        String ingredientsString = String.join(", ", selectedIngredients);

        Intent intent = new Intent(this, RecipeListActivity.class);
        intent.putExtra("search_type", "by_ingredients");
        intent.putExtra("ingredients", ingredientsString);
        startActivity(intent);
    }

    private void openAllRecipes() {
        Intent intent = new Intent(this, RecipeListActivity.class);
        intent.putExtra("search_type", "all");
        startActivity(intent);
    }

    private void openHistory() {
        Intent intent = new Intent(this, HistoryActivity.class);
        startActivity(intent);
    }

    private void openFavorites() {
        Intent intent = new Intent(this, FavoritesActivity.class);
        startActivity(intent);
    }

    private void openFilters() {
        // Показать диалог с фильтрами
        String[] filterOptions = {
                "🟢 Легкие рецепты",
                "🟡 Средней сложности",
                "🔴 Сложные рецепты",
                "⚡ До 15 минут",
                "⏰ До 30 минут",
                "🕐 До 60 минут"
        };

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Фильтры");
        builder.setItems(filterOptions, (dialog, which) -> {
            applyFilter(which);
        });
        builder.show();
    }

    private void applyFilter(int filterType) {
        Intent intent = new Intent(this, RecipeListActivity.class);

        switch (filterType) {
            case 0: // Легкие
                intent.putExtra("search_type", "difficulty");
                intent.putExtra("difficulty", "easy");
                break;
            case 1: // Средние
                intent.putExtra("search_type", "difficulty");
                intent.putExtra("difficulty", "medium");
                break;
            case 2: // Сложные
                intent.putExtra("search_type", "difficulty");
                intent.putExtra("difficulty", "hard");
                break;
            case 3: // До 15 минут
                intent.putExtra("search_type", "max_time");
                intent.putExtra("max_time", 15);
                break;
            case 4: // До 30 минут
                intent.putExtra("search_type", "max_time");
                intent.putExtra("max_time", 30);
                break;
            case 5: // До 60 минут
                intent.putExtra("search_type", "max_time");
                intent.putExtra("max_time", 60);
                break;
        }

        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_filters) {
            openFilters();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        sessionManager.logout();
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Обновить статистику при возврате на экран
        updateStats();
    }
}