package com.recipefinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recipefinder.app.R;
import com.recipefinder.app.models.Recipe;
import com.recipefinder.app.utils.FavoriteManager;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<Recipe> recipes;
    private OnHistoryClickListener listener;
    private FavoriteManager favoriteManager;

    public interface OnHistoryClickListener {
        void onHistoryClick(Recipe recipe);
        void onFavoriteClick(Recipe recipe);
    }

    public HistoryAdapter(List<Recipe> recipes, FavoriteManager favoriteManager) {
        this.recipes = recipes;
        this.favoriteManager = favoriteManager;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe);

        // Установить состояние кнопки избранного
        boolean isFavorite = favoriteManager.isFavorite(recipe.getId());
        holder.favoriteButton.setText(isFavorite ? "❤️" : "🤍");

        // Обработчики кликов
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHistoryClick(recipe);
            }
        });

        holder.favoriteButton.setOnClickListener(v -> {
            favoriteManager.toggleFavorite(recipe.getId());
            boolean newState = favoriteManager.isFavorite(recipe.getId());
            holder.favoriteButton.setText(newState ? "❤️" : "🤍");

            if (listener != null) {
                listener.onFavoriteClick(recipe);
            }
        });
    }

    public void setOnHistoryClickListener(OnHistoryClickListener listener) {
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return recipes != null ? recipes.size() : 0;
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView recipeTitle;
        TextView recipeTime;
        Button favoriteButton;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeTitle = itemView.findViewById(R.id.recipe_title);
            recipeTime = itemView.findViewById(R.id.recipe_time);
            favoriteButton = itemView.findViewById(R.id.favorite_button);
        }

        public void bind(Recipe recipe) {
            recipeTitle.setText(recipe.getTitle());
            recipeTime.setText("🕐 " + recipe.getCookingTimeText());
        }
    }
}