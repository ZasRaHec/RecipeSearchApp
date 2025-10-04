package com.recipefinder.app.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recipefinder.app.R;
import com.recipefinder.app.adapters.RecipeAdapter;
import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.utils.FavoriteManager;
import com.recipefinder.app.utils.RecipeHistoryManager;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFavorites;
    private LinearLayout layoutEmptyFavorites;
    private TextView textViewEmptyMessage;
    private TextView textViewStats;
    private ProgressBar progressBar;

    private RecipeAdapter favoritesAdapter;
    private List<Recipe> favoriteRecipes;
    private FavoriteManager favoriteManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // Инициализация менеджеров
        favoriteManager = new FavoriteManager(this);

        // Настройка UI
        initializeViews();
        setupToolbar();
        setupRecyclerView();

        // Загрузить избранное
        loadFavorites();
    }

    private void initializeViews() {
        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);
        layoutEmptyFavorites = findViewById(R.id.layoutEmptyFavorites);
        textViewEmptyMessage = findViewById(R.id.textViewEmptyMessage);
        textViewStats = findViewById(R.id.textViewStats);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Избранные рецепты");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        favoriteRecipes = new ArrayList<>();
        favoritesAdapter = new RecipeAdapter(favoriteRecipes, favoriteManager);

        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFavorites.setAdapter(favoritesAdapter);

        // Обработчик кликов
        favoritesAdapter.setOnItemClickListener(new RecipeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Recipe recipe) {
                // Добавить в историю при просмотре
                RecipeHistoryManager.addToHistory(FavoritesActivity.this, recipe.getId());

                // Открыть детальный просмотр
                Intent intent = new Intent(FavoritesActivity.this, RecipeDetailActivity.class);
                intent.putExtra("recipe_id", recipe.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Recipe recipe) {
                // При удалении из избранного - убрать из списка
                boolean isFavorite = favoriteManager.isFavorite(recipe.getId());

                if (!isFavorite) {
                    // Удалить из списка
                    favoriteRecipes.remove(recipe);
                    favoritesAdapter.notifyDataSetChanged();

                    Toast.makeText(FavoritesActivity.this,
                            "Удалено из избранного", Toast.LENGTH_SHORT).show();

                    // Обновить UI
                    updateStatsAndVisibility();
                } else {
                    Toast.makeText(FavoritesActivity.this,
                            "Добавлено в избранное", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadFavorites() {
        showLoading(true);

        // Симуляция загрузки
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                List<Recipe> favorites = favoriteManager.getFavoriteRecipes();

                favoriteRecipes.clear();
                favoriteRecipes.addAll(favorites);
                favoritesAdapter.notifyDataSetChanged();

                showLoading(false);
                updateStatsAndVisibility();
            }
        }, 500);
    }

    private void updateStatsAndVisibility() {
        int favoriteCount = favoriteRecipes.size();

        if (favoriteCount == 0) {
            // Показать пустое состояние
            recyclerViewFavorites.setVisibility(View.GONE);
            layoutEmptyFavorites.setVisibility(View.VISIBLE);
            textViewStats.setVisibility(View.GONE);

            textViewEmptyMessage.setText("У вас пока нет избранных рецептов\n\n" +
                    "Нажмите на ❤️ в любом рецепте,\n" +
                    "чтобы добавить его в избранное.\n\n" +
                    "Так вы сможете быстро найти\n" +
                    "свои любимые блюда!");

        } else {
            // Показать список избранного
            recyclerViewFavorites.setVisibility(View.VISIBLE);
            layoutEmptyFavorites.setVisibility(View.GONE);
            textViewStats.setVisibility(View.VISIBLE);

            // Обновить статистику
            updateStats(favoriteCount);
        }
    }

    private void updateStats(int favoriteCount) {
        String statsText;

        if (favoriteCount == 1) {
            statsText = "❤️ 1 рецепт в избранном";
        } else if (favoriteCount < 5) {
            statsText = "❤️ " + favoriteCount + " рецепта в избранном";
        } else {
            statsText = "❤️ " + favoriteCount + " рецептов в избранном";
        }

        textViewStats.setText(statsText);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_favorites, menu);

        // Скрыть кнопку очистки если нет избранных
        MenuItem clearItem = menu.findItem(R.id.action_clear_favorites);
        if (clearItem != null) {
            clearItem.setVisible(!favoriteRecipes.isEmpty());
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_clear_favorites) {
            showClearFavoritesDialog();
            return true;
        } else if (id == R.id.action_view_history) {
            openHistoryActivity();
            return true;
        } else if (id == R.id.action_sort_favorites) {
            showSortDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showClearFavoritesDialog() {
        if (favoriteRecipes.isEmpty()) {
            Toast.makeText(this, "Список избранного уже пуст", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Очистить избранное")
                .setMessage("Вы действительно хотите удалить все избранные рецепты?\n\nЭто действие нельзя отменить.")
                .setPositiveButton("Очистить", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        clearFavorites();
                    }
                })
                .setNegativeButton("Отмена", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void clearFavorites() {
        favoriteManager.clearFavorites();

        favoriteRecipes.clear();
        favoritesAdapter.notifyDataSetChanged();
        updateStatsAndVisibility();

        // Обновить меню
        invalidateOptionsMenu();

        Toast.makeText(this, "Избранное очищено", Toast.LENGTH_SHORT).show();
    }

    private void showSortDialog() {
        String[] sortOptions = {
                "По названию (А-Я)",
                "По названию (Я-А)",
                "По времени приготовления (возрастание)",
                "По времени приготовления (убывание)",
                "По сложности"
        };

        new AlertDialog.Builder(this)
                .setTitle("Сортировка")
                .setItems(sortOptions, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        sortFavorites(which);
                    }
                })
                .show();
    }

    private void sortFavorites(int sortType) {
        List<Recipe> sortedList = new ArrayList<>(favoriteRecipes);

        switch (sortType) {
            case 0: // По названию А-Я
                sortedList.sort((r1, r2) -> r1.getTitle().compareToIgnoreCase(r2.getTitle()));
                break;

            case 1: // По названию Я-А
                sortedList.sort((r1, r2) -> r2.getTitle().compareToIgnoreCase(r1.getTitle()));
                break;

            case 2: // По времени возрастание
                sortedList.sort((r1, r2) -> Integer.compare(r1.getCookingTime(), r2.getCookingTime()));
                break;

            case 3: // По времени убывание
                sortedList.sort((r1, r2) -> Integer.compare(r2.getCookingTime(), r1.getCookingTime()));
                break;

            case 4: // По сложности
                sortedList.sort((r1, r2) -> {
                    int diff1 = getDifficultyWeight(r1.getDifficulty());
                    int diff2 = getDifficultyWeight(r2.getDifficulty());
                    return Integer.compare(diff1, diff2);
                });
                break;
        }

        favoriteRecipes.clear();
        favoriteRecipes.addAll(sortedList);
        favoritesAdapter.notifyDataSetChanged();

        Toast.makeText(this, "Список отсортирован", Toast.LENGTH_SHORT).show();
    }

    private int getDifficultyWeight(String difficulty) {
        switch (difficulty.toLowerCase()) {
            case "easy": return 1;
            case "medium": return 2;
            case "hard": return 3;
            default: return 0;
        }
    }

    private void openHistoryActivity() {
        Intent intent = new Intent(this, HistoryActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Перезагрузить избранное при возврате на экран
        loadFavorites();

        // Обновить меню
        invalidateOptionsMenu();
    }

    /**
     * Метод для кнопки "Найти рецепты" в пустом состоянии
     */
    public void goToMainActivity(View view) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    /**
     * Получить количество избранных рецептов
     */
    public int getFavoritesCount() {
        return favoriteRecipes != null ? favoriteRecipes.size() : 0;
    }

    /**
     * Проверить, пусто ли избранное
     */
    public boolean isFavoritesEmpty() {
        return getFavoritesCount() == 0;
    }

    /**
     * Обновить избранное извне
     */
    public void refreshFavorites() {
        loadFavorites();
    }
}