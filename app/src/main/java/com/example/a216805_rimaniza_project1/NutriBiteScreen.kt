package com.example.a216805_rimaniza_project1

import androidx.annotation.StringRes

// Menentukan semua laluan screen dalam apps NutriBite
enum class NutriBiteScreen(@StringRes val title: Int) {
    Recipes(title = R.string.recipes),
    Communities(title = R.string.communities),
    Planner(title = R.string.planner),
    Profile(title = R.string.profile),
    RecipeDetails(title = R.string.recipe_details),
    SavedRecipes(title = R.string.saved_recipes),

    Login(title = R.string.login),
    SignUp(title = R.string.sign_up)
}


