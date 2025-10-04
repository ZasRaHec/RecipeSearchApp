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
import com.recipefinder.app.models.Ingredient;
import com.recipefinder.app.utils.FavoriteManager;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {
    private List<Recipe> recipes;
    private OnItemClickListener listener;
    private FavoriteManager favoriteManager;

    public interface OnItemClickListener {
        void onItemClick(Recipe recipe);
        void onFavoriteClick(Recipe recipe);
    }

    public RecipeAdapter(List<Recipe> recipes, FavoriteManager favoriteManager) {
        this.recipes = recipes;
        this.favoriteManager = favoriteManager;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe);

        // Установить состояние кнопки избранного
        boolean isFavorite = favoriteManager.isFavorite(recipe.getId());
        holder.favoriteButton.setSelected(isFavorite);
        holder.favoriteButton.setText(isFavorite ? "❤️" : "🤍");

        // Обработчики кликов
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(recipe);
            }
        });

        holder.favoriteButton.setOnClickListener(v -> {
            favoriteManager.toggleFavorite(recipe.getId());
            boolean newState = favoriteManager.isFavorite(recipe.getId());
            holder.favoriteButton.setSelected(newState);
            holder.favoriteButton.setText(newState ? "❤️" : "🤍");

            if (listener != null) {
                listener.onFavoriteClick(recipe);
            }
        });
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView ingredientsTextView;
        TextView timeTextView;
        Button favoriteButton;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.recipe_title);
            ingredientsTextView = itemView.findViewById(R.id.recipe_ingredients);
            timeTextView = itemView.findViewById(R.id.recipe_time);
            favoriteButton = itemView.findViewById(R.id.favorite_button);
        }

        public void bind(Recipe recipe) {
            titleTextView.setText(recipe.getTitle());

            List<Ingredient> ingredients = recipe.getIngredients();
            StringBuilder ingredientsText = new StringBuilder();

            int maxDisplay = Math.min(3, ingredients.size());
            for (int i = 0; i < maxDisplay; i++) {
                if (i > 0) ingredientsText.append(", ");
                ingredientsText.append(ingredients.get(i).getName());
            }

            if (ingredients.size() > 3) {
                ingredientsText.append("...");
            }

            ingredientsTextView.setText(ingredientsText.toString());
            timeTextView.setText(recipe.getCookingTimeText());
        }
    }
}