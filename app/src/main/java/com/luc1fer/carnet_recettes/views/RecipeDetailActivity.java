package com.luc1fer.carnet_recettes.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.luc1fer.carnet_recettes.CarnetApp;
import com.luc1fer.carnet_recettes.R;
import com.luc1fer.carnet_recettes.models.Ingredient;
import com.luc1fer.carnet_recettes.models.Recipe;
import com.luc1fer.carnet_recettes.util.PhotoHelper;
import com.luc1fer.carnet_recettes.viewmodels.RecipeViewModel;

import java.util.List;

/** Écran 3 : fiche recette avec quantités recalculées selon le nombre de personnes. */
public class RecipeDetailActivity extends AppCompatActivity {

    private static final String EXTRA_RECIPE_ID = "recipe_id";
    private static final String STATE_TARGET_SERVINGS = "target_servings";

    public static Intent newIntent(Context context, String recipeId) {
        Intent intent = new Intent(context, RecipeDetailActivity.class);
        intent.putExtra(EXTRA_RECIPE_ID, recipeId);
        return intent;
    }

    private RecipeViewModel viewModel;
    private Recipe recipe;
    private int targetServings;

    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private ImageView imageHeader;
    private View headerPlaceholder;
    private TextView textTitle;
    private TextView textBaseServings;
    private TextView textPortions;
    private TextView textRatio;
    private MaterialButton buttonMinus;
    private MaterialButton buttonPlus;
    private LinearLayout ingredientsContainer;
    private MaterialCardView cardIngredients;
    private View sectionInstructions;
    private MaterialCardView cardInstructions;
    private TextView textInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        viewModel = ((CarnetApp) getApplication()).getViewModel();
        String id = getIntent().getStringExtra(EXTRA_RECIPE_ID);
        recipe = id != null ? viewModel.getById(id) : null;
        if (recipe == null) {
            finish();
            return;
        }
        targetServings = savedInstanceState != null
                ? savedInstanceState.getInt(STATE_TARGET_SERVINGS, recipe.getServings())
                : recipe.getServings();
        if (targetServings < 1) {
            targetServings = 1;
        }

        bindViews();
        setupToolbar();
        setupHeader();
        setupPortionsButtons();
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TARGET_SERVINGS, targetServings);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Recipe fresh = viewModel.getById(recipe.getId());
        if (fresh == null) {
            finish();
            return;
        }
        if (fresh != recipe) {
            recipe = fresh;
        }
        setupHeader();
        render();
    }

    private void bindViews() {
        appBar = findViewById(R.id.appBar);
        toolbar = findViewById(R.id.toolbarDetail);
        imageHeader = findViewById(R.id.imageHeader);
        headerPlaceholder = findViewById(R.id.headerPlaceholder);
        textTitle = findViewById(R.id.textTitle);
        textBaseServings = findViewById(R.id.textBaseServings);
        textPortions = findViewById(R.id.textPortions);
        textRatio = findViewById(R.id.textRatio);
        buttonMinus = findViewById(R.id.buttonMinus);
        buttonPlus = findViewById(R.id.buttonPlus);
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
        cardIngredients = findViewById(R.id.cardIngredients);
        sectionInstructions = findViewById(R.id.sectionInstructions);
        cardInstructions = findViewById(R.id.cardInstructions);
        textInstructions = findViewById(R.id.textInstructions);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_detail);
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        appBar.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            boolean collapsed = Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange();
            toolbar.setTitle(collapsed ? recipe.getName() : "");
        });
    }

    private boolean onMenuItemClick(MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            startActivity(RecipeFormActivity.newIntent(this, recipe.getId()));
            return true;
        }
        return false;
    }

    private void setupHeader() {
        Bitmap bitmap = PhotoHelper.loadBitmap(recipe.getPhotoPath(), 1200);
        boolean hasPhoto = bitmap != null;
        if (hasPhoto) {
            imageHeader.setImageBitmap(bitmap);
            imageHeader.setVisibility(View.VISIBLE);
            headerPlaceholder.setVisibility(View.GONE);
        } else {
            imageHeader.setImageDrawable(null);
            imageHeader.setVisibility(View.GONE);
            headerPlaceholder.setVisibility(View.VISIBLE);
        }

        int iconColor = hasPhoto
                ? android.graphics.Color.WHITE
                : resolveColor(com.google.android.material.R.attr.colorOnSurface);
        Drawable navIcon = AppCompatResources.getDrawable(this, R.drawable.ic_arrow_back);
        if (navIcon != null) {
            navIcon = navIcon.mutate();
            navIcon.setTint(iconColor);
            toolbar.setNavigationIcon(navIcon);
        }
        MenuItem editItem = toolbar.getMenu().findItem(R.id.action_edit);
        if (editItem != null) {
            Drawable editIcon = AppCompatResources.getDrawable(this, R.drawable.ic_edit);
            if (editIcon != null) {
                editIcon = editIcon.mutate();
                editIcon.setTint(iconColor);
                editItem.setIcon(editIcon);
            }
        }
    }

    private void setupPortionsButtons() {
        buttonMinus.setOnClickListener(v -> {
            if (targetServings > 1) {
                targetServings--;
                render();
            }
        });
        buttonPlus.setOnClickListener(v -> {
            if (targetServings < 100) {
                targetServings++;
                render();
            }
        });
    }

    private void render() {
        textTitle.setText(recipe.getName());
        int base = recipe.getServings();
        textBaseServings.setText("Recette de base pour " + base
                + (base > 1 ? " personnes" : " personne"));
        textPortions.setText(targetServings
                + (targetServings > 1 ? " personnes" : " personne"));

        buttonMinus.setEnabled(targetServings > 1);
        buttonMinus.setAlpha(targetServings > 1 ? 1f : 0.4f);
        buttonPlus.setEnabled(targetServings < 100);
        buttonPlus.setAlpha(targetServings < 100 ? 1f : 0.4f);

        boolean scaled = targetServings != base;
        if (scaled) {
            double ratio = (double) targetServings / base;
            textRatio.setText("× " + Recipe.formatQuantity(ratio));
            textRatio.setVisibility(View.VISIBLE);
        } else {
            textRatio.setVisibility(View.GONE);
        }

        renderIngredients(scaled);

        boolean hasInstructions = !recipe.getInstructions().trim().isEmpty();
        int instructionsVisibility = hasInstructions ? View.VISIBLE : View.GONE;
        sectionInstructions.setVisibility(instructionsVisibility);
        cardInstructions.setVisibility(instructionsVisibility);
        textInstructions.setText(recipe.getInstructions().trim());

        // État du titre de la toolbar selon le défilement.
        toolbar.setTitle("");
    }

    private void renderIngredients(boolean scaled) {
        ingredientsContainer.removeAllViews();
        List<Ingredient> ingredients = recipe.getIngredients();

        if (ingredients.isEmpty()) {
            cardIngredients.setVisibility(View.GONE);
            return;
        }
        cardIngredients.setVisibility(View.VISIBLE);

        List<Ingredient> scaledList = recipe.scaledIngredients(targetServings);
        int primaryColor = resolveColor(com.google.android.material.R.attr.colorPrimary);
        int onSurfaceColor = resolveColor(com.google.android.material.R.attr.colorOnSurface);
        int dividerColor = resolveColor(com.google.android.material.R.attr.colorOutlineVariant);

        for (int i = 0; i < scaledList.size(); i++) {
            Ingredient original = ingredients.get(i);
            Ingredient current = scaledList.get(i);

            View row = LayoutInflater.from(this)
                    .inflate(R.layout.item_ingredient_detail, ingredientsContainer, false);
            TextView textIndex = row.findViewById(R.id.textIndex);
            TextView textName = row.findViewById(R.id.textIngredientName);
            TextView textBase = row.findViewById(R.id.textBaseQuantity);
            TextView textQuantity = row.findViewById(R.id.textIngredientQuantity);

            textIndex.setText(String.valueOf(i + 1));
            textName.setText(current.getName());
            if (scaled) {
                textBase.setVisibility(View.VISIBLE);
                textBase.setText("base : " + Recipe.formatQuantity(original.getQuantity())
                        + " " + original.getUnit());
                textQuantity.setTextColor(primaryColor);
            } else {
                textBase.setVisibility(View.GONE);
                textQuantity.setTextColor(onSurfaceColor);
            }
            textQuantity.setText(Recipe.formatQuantity(current.getQuantity())
                    + " " + current.getUnit());

            ingredientsContainer.addView(row);

            if (i < scaledList.size() - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(dividerColor);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
                params.setMarginStart(dp(62));
                divider.setLayoutParams(params);
                ingredientsContainer.addView(divider);
            }
        }

        ingredientsContainer.setAlpha(0f);
        ingredientsContainer.animate().alpha(1f).setDuration(180).start();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int resolveColor(int attr) {
        android.util.TypedValue value = new android.util.TypedValue();
        if (getTheme().resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) {
                return ContextCompat.getColor(this, value.resourceId);
            }
            return value.data;
        }
        return android.graphics.Color.BLACK;
    }
}
