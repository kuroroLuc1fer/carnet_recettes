package com.luc1fer.carnet_recettes.models;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Recette du carnet.
 * Règle principale : les quantités sont recalculées selon le nombre de personnes.
 */
public class Recipe {

    private final String id;
    private String name;
    private int servings;
    private List<Ingredient> ingredients;
    private String photoPath;
    private String instructions;
    private final long createdAt;

    public Recipe(String id, String name, int servings, List<Ingredient> ingredients) {
        this(id, name, servings, ingredients, null, "", System.currentTimeMillis());
    }

    public Recipe(String id, String name, int servings, List<Ingredient> ingredients,
                  String photoPath, String instructions, long createdAt) {
        this.id = id;
        this.name = name;
        this.servings = servings;
        this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
        this.photoPath = photoPath;
        this.instructions = instructions != null ? instructions : "";
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions != null ? instructions : "";
    }

    public long getCreatedAt() {
        return createdAt;
    }

    /** Arrondit une quantité à 2 décimales. */
    public static double roundQuantity(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Convertit une quantité en texte lisible : 2.0 -> "2", 1.50 -> "1.5",
     * 33.33 -> "33.33".
     */
    public static String formatQuantity(double value) {
        BigDecimal decimal = BigDecimal.valueOf(roundQuantity(value))
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return decimal.toPlainString();
    }

    /**
     * Règle du sujet : quantité recalculée =
     * quantité de base x nouvelles personnes / personnes de base.
     *
     * @throws IllegalArgumentException si le nombre de personnes est invalide.
     */
    public double scaledQuantity(Ingredient ingredient, int targetServings) {
        if (targetServings < 1) {
            throw new IllegalArgumentException("Le nombre de personnes doit être au moins 1");
        }
        if (servings < 1) {
            throw new IllegalArgumentException("Les personnes de base doivent être au moins 1");
        }
        return roundQuantity(ingredient.getQuantity() * targetServings / servings);
    }

    /** Retourne les ingrédients avec les quantités recalculées pour targetServings. */
    public List<Ingredient> scaledIngredients(int targetServings) {
        List<Ingredient> scaled = new ArrayList<>(ingredients.size());
        for (Ingredient ingredient : ingredients) {
            scaled.add(ingredient.withQuantity(scaledQuantity(ingredient, targetServings)));
        }
        return scaled;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("servings", servings);
        JSONArray array = new JSONArray();
        for (Ingredient ingredient : ingredients) {
            array.put(ingredient.toJson());
        }
        json.put("ingredients", array);
        if (photoPath != null) {
            json.put("photoPath", photoPath);
        }
        json.put("instructions", instructions);
        json.put("createdAt", createdAt);
        return json;
    }

    public static Recipe fromJson(JSONObject json) {
        List<Ingredient> list = new ArrayList<>();
        JSONArray array = json.optJSONArray("ingredients");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item != null) {
                    list.add(Ingredient.fromJson(item));
                }
            }
        }
        return new Recipe(
                json.optString("id", String.valueOf(System.currentTimeMillis())),
                json.optString("name", ""),
                json.optInt("servings", 1),
                list,
                json.optString("photoPath", null),
                json.optString("instructions", ""),
                json.optLong("createdAt", System.currentTimeMillis())
        );
    }
}
