package com.luc1fer.carnet_recettes.models;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Ingrédient d'une recette, avec la quantité pour le nombre de personnes de base.
 */
public class Ingredient {
    private final String name;
    private final double quantity;
    private final String unit;

    public Ingredient(String name, double quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    /** Retourne une copie de l'ingrédient avec une nouvelle quantité. */
    public Ingredient withQuantity(double newQuantity) {
        return new Ingredient(name, newQuantity, unit);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("quantity", quantity);
        json.put("unit", unit);
        return json;
    }

    public static Ingredient fromJson(JSONObject json) {
        return new Ingredient(
                json.optString("name", ""),
                json.optDouble("quantity", 0),
                json.optString("unit", "g")
        );
    }
}
