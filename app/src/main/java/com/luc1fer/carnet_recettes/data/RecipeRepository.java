package com.luc1fer.carnet_recettes.data;

import com.luc1fer.carnet_recettes.models.Recipe;

import java.util.List;

/** Contrat de persistance des recettes. */
public interface RecipeRepository {
    List<Recipe> load();
    void save(List<Recipe> recipes);
}
