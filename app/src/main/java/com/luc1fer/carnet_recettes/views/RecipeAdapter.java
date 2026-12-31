package com.luc1fer.carnet_recettes.views;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.luc1fer.carnet_recettes.R;
import com.luc1fer.carnet_recettes.models.Recipe;
import com.luc1fer.carnet_recettes.util.PhotoHelper;

import java.util.ArrayList;
import java.util.List;

/** Adapter de la liste des recettes. */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    public interface Callbacks {
        void onOpen(Recipe recipe);
        void onDelete(Recipe recipe);
    }

    private final List<Recipe> items = new ArrayList<>();
    private final Callbacks callbacks;

    public RecipeAdapter(Callbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void submit(List<Recipe> recipes) {
        items.clear();
        items.addAll(recipes);
        notifyDataSetChanged();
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
        Recipe recipe = items.get(position);
        holder.bind(recipe, callbacks);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imagePhoto;
        private final ImageView imagePlaceholder;
        private final TextView textName;
        private final TextView textSummary;
        private final ImageButton buttonDelete;

        RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            imagePhoto = itemView.findViewById(R.id.imagePhoto);
            imagePlaceholder = itemView.findViewById(R.id.imagePlaceholder);
            textName = itemView.findViewById(R.id.textName);
            textSummary = itemView.findViewById(R.id.textSummary);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }

        void bind(final Recipe recipe, final Callbacks callbacks) {
            textName.setText(recipe.getName());
            int servings = recipe.getServings();
            int count = recipe.getIngredients().size();
            textSummary.setText(servings + (servings > 1 ? " personnes" : " personne")
                    + " · " + count + (count > 1 ? " ingrédients" : " ingrédient"));

            Bitmap bitmap = PhotoHelper.loadBitmap(recipe.getPhotoPath(), 256);
            if (bitmap != null) {
                imagePhoto.setImageBitmap(bitmap);
                imagePhoto.setVisibility(View.VISIBLE);
                imagePlaceholder.setVisibility(View.GONE);
            } else {
                imagePhoto.setImageDrawable(null);
                imagePhoto.setVisibility(View.GONE);
                imagePlaceholder.setVisibility(View.VISIBLE);
            }

            itemView.setOnClickListener(v -> callbacks.onOpen(recipe));
            buttonDelete.setOnClickListener(v -> callbacks.onDelete(recipe));
        }
    }
}
