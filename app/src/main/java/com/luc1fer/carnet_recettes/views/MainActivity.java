package com.luc1fer.carnet_recettes.views;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.luc1fer.carnet_recettes.CarnetApp;
import com.luc1fer.carnet_recettes.R;
import com.luc1fer.carnet_recettes.models.Recipe;
import com.luc1fer.carnet_recettes.util.PhotoHelper;
import com.luc1fer.carnet_recettes.viewmodels.RecipeViewModel;

import java.util.List;

/** Écran 1 : liste des recettes enregistrées. */
public class MainActivity extends AppCompatActivity implements RecipeViewModel.Listener {

    private RecipeViewModel viewModel;
    private RecipeAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyState;
    private TextView textEmptyTitle;
    private TextView textEmptySubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = ((CarnetApp) getApplication()).getViewModel();

        recyclerView = findViewById(R.id.recyclerRecipes);
        emptyState = findViewById(R.id.emptyState);
        textEmptyTitle = findViewById(R.id.textEmptyTitle);
        textEmptySubtitle = findViewById(R.id.textEmptySubtitle);

        adapter = new RecipeAdapter(new RecipeAdapter.Callbacks() {
            @Override
            public void onOpen(Recipe recipe) {
                startActivity(RecipeDetailActivity.newIntent(MainActivity.this, recipe.getId()));
            }

            @Override
            public void onDelete(Recipe recipe) {
                confirmDelete(recipe);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(false);

        TextInputEditText editSearch = findViewById(R.id.editSearch);
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                startActivity(RecipeFormActivity.newIntent(this, null)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.addListener(this);
        refresh();
    }

    @Override
    protected void onStop() {
        viewModel.removeListener(this);
        super.onStop();
    }

    @Override
    public void onRecipesChanged() {
        refresh();
    }

    private void refresh() {
        List<Recipe> recipes = viewModel.getRecipes();
        adapter.submit(recipes);

        boolean empty = recipes.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            boolean searching = !viewModel.getQuery().isEmpty();
            if (searching) {
                textEmptyTitle.setText("Aucun résultat");
                textEmptySubtitle.setText(
                        "Aucune recette ne correspond à votre recherche.");
            } else {
                textEmptyTitle.setText("Aucune recette pour le moment");
                textEmptySubtitle.setText(
                        "Touchez « Nouvelle recette » pour ajouter votre premier plat "
                                + "avec sa photo et ses ingrédients.");
            }
        }
    }

    private void confirmDelete(Recipe recipe) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer la recette ?")
                .setMessage("« " + recipe.getName() + " » sera supprimée définitivement.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    viewModel.deleteRecipe(recipe.getId());
                    PhotoHelper.deleteQuietly(recipe.getPhotoPath());
                })
                .show();
    }
}
