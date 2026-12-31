package com.luc1fer.carnet_recettes.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.luc1fer.carnet_recettes.CarnetApp;
import com.luc1fer.carnet_recettes.R;
import com.luc1fer.carnet_recettes.models.Ingredient;
import com.luc1fer.carnet_recettes.models.Recipe;
import com.luc1fer.carnet_recettes.util.PhotoHelper;
import com.luc1fer.carnet_recettes.viewmodels.RecipeViewModel;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Écran 2 : formulaire d'ajout / modification d'une recette avec validation. */
public class RecipeFormActivity extends AppCompatActivity {

    private static final String EXTRA_RECIPE_ID = "recipe_id";

    private static final String[] UNITS = {
            "g", "kg", "ml", "cl", "l",
            "c. à soupe", "c. à café", "pièce(s)", "pincée"
    };

    public static Intent newIntent(Context context, String recipeId) {
        Intent intent = new Intent(context, RecipeFormActivity.class);
        if (recipeId != null) {
            intent.putExtra(EXTRA_RECIPE_ID, recipeId);
        }
        return intent;
    }

    private static class IngredientRow {
        View root;
        TextInputLayout layoutName;
        TextInputLayout layoutQuantity;
        TextInputEditText editName;
        TextInputEditText editQuantity;
        MaterialAutoCompleteTextView editUnit;
        ImageButton buttonRemove;
        String unit = "g";
    }

    private RecipeViewModel viewModel;
    private Recipe editingRecipe;
    private String photoPath;

    private ScrollView scrollForm;
    private MaterialCardView photoPicker;
    private ImageView imagePhotoPreview;
    private LinearLayout photoPlaceholder;
    private TextView photoEditBadge;
    private TextInputLayout layoutName;
    private TextInputLayout layoutServings;
    private TextInputEditText editName;
    private TextInputEditText editServings;
    private TextInputEditText editInstructions;
    private LinearLayout ingredientsContainer;
    private MaterialButton buttonSave;

    private final List<IngredientRow> rows = new ArrayList<>();

    private String pendingCameraPath;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_form);

        viewModel = ((CarnetApp) getApplication()).getViewModel();

        String recipeId = getIntent().getStringExtra(EXTRA_RECIPE_ID);
        if (recipeId != null) {
            editingRecipe = viewModel.getById(recipeId);
        }
        if (editingRecipe != null) {
            photoPath = editingRecipe.getPhotoPath();
        }

        bindViews();
        setupToolbar();
        setupPhotoPickers();

        if (editingRecipe != null) {
            prefillForm();
        } else {
            addIngredientRow("", "", "g");
            editServings.setText("4");
        }
        updatePhotoPreview();
    }

    private void bindViews() {
        scrollForm = findViewById(R.id.scrollForm);
        photoPicker = findViewById(R.id.photoPicker);
        imagePhotoPreview = findViewById(R.id.imagePhotoPreview);
        photoPlaceholder = findViewById(R.id.photoPlaceholder);
        photoEditBadge = findViewById(R.id.photoEditBadge);
        layoutName = findViewById(R.id.layoutName);
        layoutServings = findViewById(R.id.layoutServings);
        editName = findViewById(R.id.editName);
        editServings = findViewById(R.id.editServings);
        editInstructions = findViewById(R.id.editInstructions);
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
        buttonSave = findViewById(R.id.buttonSave);

        photoPicker.setOnClickListener(v -> showPhotoOptions());

        findViewById(R.id.buttonAddIngredient).setOnClickListener(v -> {
            addIngredientRow("", "", "g");
            scrollForm.post(() -> scrollForm.fullScroll(View.FOCUS_DOWN));
        });

        editName.addTextChangedListener(new SimpleWatcher(() -> layoutName.setError(null)));
        editServings.addTextChangedListener(new SimpleWatcher(() -> layoutServings.setError(null)));

        buttonSave.setOnClickListener(v -> save());
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarForm);
        toolbar.setTitle(editingRecipe != null ? "Modifier la recette" : "Nouvelle recette");
        toolbar.setNavigationOnClickListener(v -> finish());
        buttonSave.setText(editingRecipe != null
                ? "Enregistrer les modifications"
                : "Ajouter la recette");
    }

    private void setupPhotoPickers() {
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success) {
                        if (photoPath != null) {
                            PhotoHelper.deleteQuietly(photoPath);
                        }
                        photoPath = pendingCameraPath;
                        updatePhotoPreview();
                    } else {
                        PhotoHelper.deleteQuietly(pendingCameraPath);
                    }
                    pendingCameraPath = null;
                });

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri == null) {
                        return;
                    }
                    try {
                        String copied = PhotoHelper.copyFromUri(this, uri);
                        if (photoPath != null) {
                            PhotoHelper.deleteQuietly(photoPath);
                        }
                        photoPath = copied;
                        updatePhotoPreview();
                    } catch (IOException e) {
                        Toast.makeText(this,
                                "Impossible de lire l'image : " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showPhotoOptions() {
        List<String> options = new ArrayList<>();
        options.add("Prendre une photo avec la caméra");
        options.add("Choisir dans la galerie");
        if (photoPath != null) {
            options.add("Retirer la photo");
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Photo du plat")
                .setItems(options.toArray(new String[0]), (dialog, which) -> {
                    if (which == 0) {
                        launchCamera();
                    } else if (which == 1) {
                        pickImageLauncher.launch("image/*");
                    } else {
                        String old = photoPath;
                        photoPath = null;
                        PhotoHelper.deleteQuietly(old);
                        updatePhotoPreview();
                    }
                })
                .show();
    }

    private void launchCamera() {
        File target = PhotoHelper.newPhotoFile(this);
        pendingCameraPath = target.getAbsolutePath();
        try {
            Uri uri = PhotoHelper.createCameraUri(this, target);
            takePictureLauncher.launch(uri);
        } catch (Exception e) {
            pendingCameraPath = null;
            Toast.makeText(this,
                    "Aucune application caméra disponible : " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void updatePhotoPreview() {
        Bitmap bitmap = PhotoHelper.loadBitmap(photoPath, 960);
        if (bitmap != null) {
            imagePhotoPreview.setImageBitmap(bitmap);
            imagePhotoPreview.setVisibility(View.VISIBLE);
            photoPlaceholder.setVisibility(View.GONE);
            photoEditBadge.setVisibility(View.VISIBLE);
        } else {
            imagePhotoPreview.setImageDrawable(null);
            imagePhotoPreview.setVisibility(View.GONE);
            photoPlaceholder.setVisibility(View.VISIBLE);
            photoEditBadge.setVisibility(View.GONE);
        }
    }

    private void prefillForm() {
        editName.setText(editingRecipe.getName());
        editServings.setText(String.valueOf(editingRecipe.getServings()));
        editInstructions.setText(editingRecipe.getInstructions());
        List<Ingredient> ingredients = editingRecipe.getIngredients();
        if (ingredients.isEmpty()) {
            addIngredientRow("", "", "g");
        } else {
            for (Ingredient ingredient : ingredients) {
                String unit = Arrays.asList(UNITS).contains(ingredient.getUnit())
                        ? ingredient.getUnit() : "g";
                addIngredientRow(
                        ingredient.getName(),
                        Recipe.formatQuantity(ingredient.getQuantity()),
                        unit);
            }
        }
    }

    private void addIngredientRow(String name, String quantity, String unit) {
        View rowView = LayoutInflater.from(this)
                .inflate(R.layout.item_ingredient_edit, ingredientsContainer, false);
        IngredientRow row = new IngredientRow();
        row.root = rowView;
        row.layoutName = rowView.findViewById(R.id.layoutIngredientName);
        row.layoutQuantity = rowView.findViewById(R.id.layoutIngredientQuantity);
        row.editName = rowView.findViewById(R.id.editIngredientName);
        row.editQuantity = rowView.findViewById(R.id.editIngredientQuantity);
        row.editUnit = rowView.findViewById(R.id.editIngredientUnit);
        row.buttonRemove = rowView.findViewById(R.id.buttonRemoveIngredient);
        row.unit = unit;

        row.editName.setText(name);
        row.editQuantity.setText(quantity);
        row.editUnit.setText(unit, false);
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, UNITS);
        row.editUnit.setAdapter(unitAdapter);
        row.editUnit.setOnItemClickListener((parent, view, position, id) -> {
            row.unit = UNITS[position];
            row.editUnit.setText(row.unit, false);
        });

        row.editName.addTextChangedListener(new SimpleWatcher(() -> row.layoutName.setError(null)));
        row.editQuantity.addTextChangedListener(
                new SimpleWatcher(() -> row.layoutQuantity.setError(null)));

        row.buttonRemove.setOnClickListener(v -> {
            if (rows.size() <= 1) {
                return;
            }
            rows.remove(row);
            ingredientsContainer.removeView(rowView);
            updateRemoveButtons();
        });

        rows.add(row);
        ingredientsContainer.addView(rowView);
        updateRemoveButtons();
    }

    private void updateRemoveButtons() {
        boolean canRemove = rows.size() > 1;
        for (IngredientRow row : rows) {
            row.buttonRemove.setEnabled(canRemove);
            row.buttonRemove.setAlpha(canRemove ? 1f : 0.35f);
        }
    }

    private boolean validate() {
        boolean valid = true;
        layoutName.setError(null);
        layoutServings.setError(null);
        for (IngredientRow row : rows) {
            row.layoutName.setError(null);
            row.layoutQuantity.setError(null);
        }

        String name = text(editName);
        if (name.isEmpty()) {
            layoutName.setError("Le nom du plat est obligatoire");
            valid = false;
        } else if (name.length() < 2) {
            layoutName.setError("Le nom est trop court");
            valid = false;
        }

        String servingsText = text(editServings);
        if (servingsText.isEmpty()) {
            layoutServings.setError("Indiquez le nombre de personnes");
            valid = false;
        } else {
            try {
                int servings = Integer.parseInt(servingsText);
                if (servings < 1) {
                    layoutServings.setError("Au moins 1 personne");
                    valid = false;
                } else if (servings > 100) {
                    layoutServings.setError("Maximum 100 personnes");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                layoutServings.setError("Nombre invalide");
                valid = false;
            }
        }

        for (IngredientRow row : rows) {
            String ingredientName = text(row.editName);
            if (ingredientName.isEmpty()) {
                row.layoutName.setError("Requis");
                valid = false;
            }
            String quantityText = text(row.editQuantity).replace(',', '.');
            if (quantityText.isEmpty()) {
                row.layoutQuantity.setError("Requis");
                valid = false;
            } else {
                try {
                    double quantity = Double.parseDouble(quantityText);
                    if (quantity <= 0) {
                        row.layoutQuantity.setError("> 0");
                        valid = false;
                    }
                } catch (NumberFormatException e) {
                    row.layoutQuantity.setError("Invalide");
                    valid = false;
                }
            }
        }

        if (!valid) {
            scrollToFirstError();
            Toast.makeText(this, "Veuillez corriger les champs en rouge", Toast.LENGTH_SHORT).show();
        }
        return valid;
    }

    private void scrollToFirstError() {
        View target = null;
        if (layoutName.getError() != null) {
            target = layoutName;
        } else if (layoutServings.getError() != null) {
            target = layoutServings;
        } else {
            for (IngredientRow row : rows) {
                if (row.layoutName.getError() != null) {
                    target = row.layoutName;
                    break;
                }
                if (row.layoutQuantity.getError() != null) {
                    target = row.layoutQuantity;
                    break;
                }
            }
        }
        if (target != null) {
            final View view = target;
            scrollForm.post(() -> scrollForm.smoothScrollTo(0, view.getTop()));
        }
    }

    private void save() {
        if (!validate()) {
            return;
        }
        String name = text(editName);
        int servings = Integer.parseInt(text(editServings));
        String instructions = text(editInstructions);

        List<Ingredient> ingredients = new ArrayList<>();
        for (IngredientRow row : rows) {
            String quantityText = text(row.editQuantity).replace(',', '.');
            ingredients.add(new Ingredient(
                    text(row.editName),
                    Double.parseDouble(quantityText),
                    row.unit));
        }

        if (editingRecipe != null) {
            editingRecipe.setName(name);
            editingRecipe.setServings(servings);
            editingRecipe.setIngredients(ingredients);
            editingRecipe.setInstructions(instructions);
            editingRecipe.setPhotoPath(photoPath);
            viewModel.updateRecipe(editingRecipe);
            Toast.makeText(this, "Recette mise à jour", Toast.LENGTH_SHORT).show();
        } else {
            Recipe recipe = new Recipe(
                    String.valueOf(System.currentTimeMillis()),
                    name, servings, ingredients);
            recipe.setPhotoPath(photoPath);
            recipe.setInstructions(instructions);
            viewModel.addRecipe(recipe);
            Toast.makeText(this, "Recette enregistrée", Toast.LENGTH_SHORT).show();
        }
        setResult(RESULT_OK);
        finish();
    }

    private static String text(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable != null ? editable.toString().trim() : "";
    }

    /** Petit TextWatcher qui exécute une action sans boilerplate. */
    private static class SimpleWatcher implements TextWatcher {
        private final Runnable action;

        SimpleWatcher(Runnable action) {
            this.action = action;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            action.run();
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}
