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

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistory;
    private LinearLayout layoutEmptyHistory;
    private TextView textViewEmptyMessage;
    private TextView textViewStats;
    private ProgressBar progressBar;

    private RecipeAdapter historyAdapter;
    private List<Recipe> historyRecipes;
    private FavoriteManager favoriteManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Инициализация менеджеров
        favoriteManager = new FavoriteManager(this);

        // Настройка UI
        initializeViews();
        setupToolbar();
        setupRecyclerView();

        // Загрузить историю
        loadHistory();
    }

    private void initializeViews() {
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        layoutEmptyHistory = findViewById(R.id.layoutEmptyHistory);
        textViewEmptyMessage = findViewById(R.id.textViewEmptyMessage);
        textViewStats = findViewById(R.id.textViewStats);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("История просмотров");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerView() {
        historyRecipes = new ArrayList<>();
        historyAdapter = new RecipeAdapter(historyRecipes, favoriteManager);

        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHistory.setAdapter(historyAdapter);

        // Обработчик кликов
        historyAdapter.setOnItemClickListener(new RecipeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Recipe recipe) {
                // Открыть детальный просмотр (это тоже добавит в историю)
                Intent intent = new Intent(HistoryActivity.this, RecipeDetailActivity.class);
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
                Toast.makeText(HistoryActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadHistory() {
        showLoading(true);

        // Симуляция загрузки (можно убрать в реальном приложении)
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                List<Recipe> history = RecipeHistoryManager.getHistory(HistoryActivity.this);

                historyRecipes.clear();
                historyRecipes.addAll(history);
                historyAdapter.notifyDataSetChanged();

                showLoading(false);
                updateStatsAndVisibility();
            }
        }, 500);
    }

    private void updateStatsAndVisibility() {
        int historyCount = historyRecipes.size();

        if (historyCount == 0) {
            // Показать пустое состояние
            recyclerViewHistory.setVisibility(View.GONE);
            layoutEmptyHistory.setVisibility(View.VISIBLE);
            textViewStats.setVisibility(View.GONE);

            textViewEmptyMessage.setText("История просмотров пуста\n\n" +
                    "Просмотренные рецепты будут появляться здесь.\n" +
                    "Найдите интересный рецепт и изучите его!");

        } else {
            // Показать список истории
            recyclerViewHistory.setVisibility(View.VISIBLE);
            layoutEmptyHistory.setVisibility(View.GONE);
            textViewStats.setVisibility(View.VISIBLE);

            // Обновить статистику
            updateStats(historyCount);
        }
    }

    private void updateStats(int historyCount) {
        String statsText;

        if (historyCount == 1) {
            statsText = "📊 Просмотрен 1 рецепт";
        } else if (historyCount < 5) {
            statsText = "📊 Просмотрено " + historyCount + " рецепта";
        } else {
            statsText = "📊 Просмотрено " + historyCount + " рецептов";
        }

        // Добавим информацию об избранных
        int favoriteCount = favoriteManager.getFavoriteCount();
        if (favoriteCount > 0) {
            statsText += " • ❤️ " + favoriteCount + " в избранном";
        }

        textViewStats.setText(statsText);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_clear_history) {
            showClearHistoryDialog();
            return true;
        } else if (id == R.id.action_view_favorites) {
            openFavoritesActivity();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showClearHistoryDialog() {
        if (historyRecipes.isEmpty()) {
            Toast.makeText(this, "История уже пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Очистить историю")
                .setMessage("Вы действительно хотите очистить всю историю просмотров?")
                .setPositiveButton("Очистить", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        clearHistory();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void clearHistory() {
        RecipeHistoryManager.clearHistory(this);

        historyRecipes.clear();
        historyAdapter.notifyDataSetChanged();
        updateStatsAndVisibility();

        Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
    }

    private void openFavoritesActivity() {
        Intent intent = new Intent(this, FavoritesActivity.class);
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

        // Перезагрузить историю при возврате на экран
        loadHistory();
    }

    /**
     * Получить количество рецептов в истории
     */
    public int getHistoryCount() {
        return historyRecipes != null ? historyRecipes.size() : 0;
    }

    /**
     * Проверить, пуста ли история
     */
    public boolean isHistoryEmpty() {
        return getHistoryCount() == 0;
    }

    /**
     * Обновить историю извне
     */
    public void refreshHistory() {
        loadHistory();
    }

    /**
     * Метод для кнопки "Найти рецепты" в пустом состоянии
     */
    public void goToMainActivity(View view) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }
}