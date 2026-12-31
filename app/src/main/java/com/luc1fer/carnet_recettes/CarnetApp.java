package com.luc1fer.carnet_recettes;

import android.app.Application;

import com.luc1fer.carnet_recettes.data.SharedPreferencesRecipeRepository;
import com.luc1fer.carnet_recettes.viewmodels.RecipeViewModel;

/** Application : détient le ViewModel partagé entre les écrans (MVVM). */
public class CarnetApp extends Application {

    private RecipeViewModel viewModel;

    @Override
    public void onCreate() {
        super.onCreate();
        viewModel = new RecipeViewModel(new SharedPreferencesRecipeRepository(this));
        viewModel.load();
    }

    public RecipeViewModel getViewModel() {
        return viewModel;
    }
}
