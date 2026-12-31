package com.luc1fer.carnet_recettes.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.luc1fer.carnet_recettes.models.Recipe;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Stockage persistant des recettes avec SharedPreferences (liste JSON). */
public class SharedPreferencesRecipeRepository implements RecipeRepository {

    public static final String PREFS_NAME = "carnet_recettes_prefs";
    public static final String KEY_RECIPES = "recipes_v1";

    private final SharedPreferences prefs;

    public SharedPreferencesRecipeRepository(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public List<Recipe> load() {
        List<Recipe> recipes = new ArrayList<>();
        String raw = prefs.getString(KEY_RECIPES, null);
        if (raw == null || raw.isEmpty()) {
            return recipes;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item != null) {
                    recipes.add(Recipe.fromJson(item));
                }
            }
        } catch (JSONException ignored) {
            // Données corrompues : on repart d'une liste vide.
        }
        return recipes;
    }

    @Override
    public void save(List<Recipe> recipes) {
        JSONArray array = new JSONArray();
        for (Recipe recipe : recipes) {
            try {
                array.put(recipe.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_RECIPES, array.toString()).apply();
    }
}
