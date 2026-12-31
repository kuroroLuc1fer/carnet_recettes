package com.luc1fer.carnet_recettes.viewmodels;

import com.luc1fer.carnet_recettes.data.RecipeRepository;
import com.luc1fer.carnet_recettes.models.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * ViewModel (MVVM) du carnet de recettes.
 * Ne dépend pas d'Android : il est testable avec JUnit.
 */
public class RecipeViewModel {

    public interface Listener {
        void onRecipesChanged();
    }

    private final RecipeRepository repository;
    private final List<Recipe> recipes = new ArrayList<>();
    private final List<Listener> listeners = new ArrayList<>();
    private String query = "";
    private boolean loaded = false;

    public RecipeViewModel(RecipeRepository repository) {
        this.repository = repository;
    }

    public void load() {
        recipes.clear();
        recipes.addAll(repository.load());
        loaded = true;
        notifyListeners();
    }

    public boolean isLoaded() {
        return loaded;
    }

    public void addListener(Listener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String value) {
        query = value != null ? value.trim().toLowerCase() : "";
        notifyListeners();
    }

    /** Recettes filtrées par la recherche, les plus récentes en premier. */
    public List<Recipe> getRecipes() {
        List<Recipe> filtered = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (matches(recipe)) {
                filtered.add(recipe);
            }
        }
        Collections.sort(filtered, new Comparator<Recipe>() {
            @Override
            public int compare(Recipe a, Recipe b) {
                return Long.compare(b.getCreatedAt(), a.getCreatedAt());
            }
        });
        return filtered;
    }

    private boolean matches(Recipe recipe) {
        if (query.isEmpty()) {
            return true;
        }
        if (recipe.getName().toLowerCase().contains(query)) {
            return true;
        }
        for (com.luc1fer.carnet_recettes.models.Ingredient ingredient
                : recipe.getIngredients()) {
            if (ingredient.getName().toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }

    public int getRecipeCount() {
        return recipes.size();
    }

    public Recipe getById(String id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId().equals(id)) {
                return recipe;
            }
        }
        return null;
    }

    public void addRecipe(Recipe recipe) {
        recipes.add(recipe);
        persist();
    }

    public void updateRecipe(Recipe recipe) {
        int index = indexOf(recipe.getId());
        if (index >= 0) {
            recipes.set(index, recipe);
        } else {
            recipes.add(recipe);
        }
        persist();
    }

    public void deleteRecipe(String id) {
        int index = indexOf(id);
        if (index >= 0) {
            recipes.remove(index);
            persist();
        }
    }

    private int indexOf(String id) {
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void persist() {
        repository.save(recipes);
        notifyListeners();
    }

    private void notifyListeners() {
        // Copie pour éviter ConcurrentModificationException.
        for (Listener listener : new ArrayList<>(listeners)) {
            listener.onRecipesChanged();
        }
    }
}
