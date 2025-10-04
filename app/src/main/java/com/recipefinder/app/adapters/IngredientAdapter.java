package com.recipefinder.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recipefinder.app.R;
import com.recipefinder.app.models.Ingredient;

import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder> {

    private List<Ingredient> ingredients;

    public IngredientAdapter(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        Ingredient ingredient = ingredients.get(position);
        holder.bind(ingredient);
    }

    @Override
    public int getItemCount() {
        return ingredients != null ? ingredients.size() : 0;
    }

    public static class IngredientViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewIngredientName;
        private TextView textViewIngredientQuantity;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewIngredientName = itemView.findViewById(R.id.textViewIngredientName);
            textViewIngredientQuantity = itemView.findViewById(R.id.textViewIngredientQuantity);
        }

        public void bind(Ingredient ingredient) {
            textViewIngredientName.setText(ingredient.getName());

            // Форматирование количества и единиц измерения
            String quantity = ingredient.getQuantity();
            String unit = ingredient.getUnit();

            if (quantity != null && unit != null) {
                textViewIngredientQuantity.setText(quantity + " " + unit);
            } else if (quantity != null) {
                textViewIngredientQuantity.setText(quantity);
            } else {
                textViewIngredientQuantity.setText("По вкусу");
            }
        }
    }
}