package com.luc1fer.carnet_recettes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.luc1fer.carnet_recettes.data.RecipeRepository;
import com.luc1fer.carnet_recettes.models.Ingredient;
import com.luc1fer.carnet_recettes.models.Recipe;
import com.luc1fer.carnet_recettes.viewmodels.RecipeViewModel;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Tests du ViewModel : persistance (via dépôt en mémoire) et recherche. */
public class RecipeViewModelTest {

    private static class InMemoryRepository implements RecipeRepository {
        List<Recipe> saved = new ArrayList<>();
        int saveCount = 0;

        @Override
        public List<Recipe> load() {
            return new ArrayList<>(saved);
        }

        @Override
        public void save(List<Recipe> recipes) {
            saved = new ArrayList<>(recipes);
            saveCount++;
        }
    }

    private Recipe recipe(String id, String name, long createdAt, String... ingredients) {
        List<Ingredient> list = new ArrayList<>();
        for (String ingredient : ingredients) {
            list.add(new Ingredient(ingredient, 100, "g"));
        }
        return new Recipe(id, name, 4, list, null, "", createdAt);
    }

    @Test
    public void ajoutModificationSuppressionPersistent() {
        InMemoryRepository repository = new InMemoryRepository();
        RecipeViewModel viewModel = new RecipeViewModel(repository);
        viewModel.load();
        assertTrue(viewModel.getRecipes().isEmpty());

        viewModel.addRecipe(recipe("1", "Riz sauté", 1L, "Riz"));
        viewModel.addRecipe(recipe("2", "Saka-saka", 2L, "Feuilles"));
        assertEquals(2, repository.saved.size());

        // Rechargement : les données survivent.
        RecipeViewModel reloaded = new RecipeViewModel(repository);
        reloaded.load();
        assertEquals(2, reloaded.getRecipeCount());

        Recipe edited = reloaded.getById("1");
        edited.setName("Riz sauté au poulet");
        reloaded.updateRecipe(edited);
        assertEquals("Riz sauté au poulet", repository.saved.get(0).getName());

        reloaded.deleteRecipe("2");
        assertEquals(1, reloaded.getRecipeCount());
        assertEquals(1, repository.saved.size());
    }

    @Test
    public void laRechercheFiltreParNomEtParIngredient() {
        RecipeViewModel viewModel = new RecipeViewModel(new InMemoryRepository());
        viewModel.load();
        viewModel.addRecipe(recipe("1", "Riz sauté", 1L, "Riz"));
        viewModel.addRecipe(recipe("2", "Soupe", 2L, "Poisson"));

        viewModel.setQuery("poisson");
        assertEquals(1, viewModel.getRecipes().size());
        assertEquals("Soupe", viewModel.getRecipes().get(0).getName());

        viewModel.setQuery("riz");
        assertEquals("Riz sauté", viewModel.getRecipes().get(0).getName());

        viewModel.setQuery("");
        assertEquals(2, viewModel.getRecipes().size());
    }

    @Test
    public void lesRecettesLesPlusRecentesSontEnPremier() {
        RecipeViewModel viewModel = new RecipeViewModel(new InMemoryRepository());
        viewModel.load();
        viewModel.addRecipe(recipe("old", "Ancienne", 10L));
        viewModel.addRecipe(recipe("new", "Nouvelle", 500L));
        viewModel.addRecipe(recipe("mid", "Milieu", 200L));

        List<Recipe> recipes = viewModel.getRecipes();
        assertEquals(Arrays.asList("new", "mid", "old"), Arrays.asList(
                recipes.get(0).getId(), recipes.get(1).getId(), recipes.get(2).getId()));
    }
}
