package com.luc1fer.carnet_recettes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.luc1fer.carnet_recettes.models.Ingredient;
import com.luc1fer.carnet_recettes.models.Recipe;

import org.junit.Test;

import java.util.Arrays;

/** Tests unitaires de la règle du sujet 15 : quantités recalculées par personne. */
public class RecipeTest {

    private Recipe sample() {
        return new Recipe("r1", "Poulet à la moambe", 4, Arrays.asList(
                new Ingredient("Poulet", 1000, "g"),
                new Ingredient("Huile de palme", 100, "ml"),
                new Ingredient("Oignon", 2, "pièce(s)")
        ));
    }

    @Test
    public void doublerLesPersonnesDoubleLesQuantites() {
        Recipe recipe = sample();
        assertEquals(2000, recipe.scaledIngredients(8).get(0).getQuantity(), 0.0001);
        assertEquals(200, recipe.scaledIngredients(8).get(1).getQuantity(), 0.0001);
        assertEquals(4, recipe.scaledIngredients(8).get(2).getQuantity(), 0.0001);
    }

    @Test
    public void diviserLesPersonnesParDeuxDiviseLesQuantites() {
        Recipe recipe = sample();
        assertEquals(500, recipe.scaledIngredients(2).get(0).getQuantity(), 0.0001);
        assertEquals(50, recipe.scaledIngredients(2).get(1).getQuantity(), 0.0001);
        assertEquals(1, recipe.scaledIngredients(2).get(2).getQuantity(), 0.0001);
    }

    @Test
    public void memeNombreDePersonnesQuantitesInchangees() {
        Recipe recipe = sample();
        assertEquals(1000, recipe.scaledIngredients(4).get(0).getQuantity(), 0.0001);
        assertEquals(100, recipe.scaledIngredients(4).get(1).getQuantity(), 0.0001);
        assertEquals(2, recipe.scaledIngredients(4).get(2).getQuantity(), 0.0001);
    }

    @Test
    public void lesQuantitesSontArrondiesADeuxDecimales() {
        Recipe recipe = new Recipe("r2", "Plat", 3, Arrays.asList(
                new Ingredient("Farine", 100, "g")));
        assertEquals(33.33, recipe.scaledIngredients(1).get(0).getQuantity(), 0.0001);
        assertEquals(66.67, recipe.scaledIngredients(2).get(0).getQuantity(), 0.0001);
    }

    @Test
    public void nombreDePersonnesInvalideRefuse() {
        Recipe recipe = sample();
        assertThrows(IllegalArgumentException.class, () -> recipe.scaledIngredients(0));
        assertThrows(IllegalArgumentException.class, () -> recipe.scaledIngredients(-3));
    }

    @Test
    public void formatQuantityRetireLesZerosInutiles() {
        assertEquals("2", Recipe.formatQuantity(2.0));
        assertEquals("1.5", Recipe.formatQuantity(1.50));
        assertEquals("33.33", Recipe.formatQuantity(33.33));
        assertEquals("0", Recipe.formatQuantity(0.0));
        assertEquals("1.26", Recipe.formatQuantity(1.256));
    }
}
