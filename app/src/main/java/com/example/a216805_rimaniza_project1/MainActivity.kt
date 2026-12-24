package com.example.a216805_rimaniza_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.runtime.Composable

import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable


import androidx.compose.foundation.layout.padding

import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController


import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview


import com.example.a216805_rimaniza_project1.ui.theme.A216805_RIMANIZA_PROJECT1Theme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A216805_RIMANIZA_PROJECT1Theme {
                NutriBiteApp()
            }
        }
    }
}

@Composable
fun NutriBiteApp() {

    // Mengawal navigation antara semua screens
    val navController = rememberNavController()

    // ViewModel digunakan untuk simpan dan urus data dalam apps
    //NutriBiteViewModel ni ViewModel untuk apps NutriBite
    // Semua screens akan terima instance ViewModel yang sama
    val nutriBiteViewModel: NutriBiteViewModel = viewModel()

    // Mendapatkan route screen yang tengah active
    val backStackEntry by navController.currentBackStackEntryAsState()

    // Mendapatkan nama route bagi screen yang tengah active
    // ?. bermaksud currentRoute boleh menjadi null
    val currentRoute = backStackEntry?.destination?.route

    // Senarai tab utama berdasarkan jenis pengguna.
    // Admin: Recipes, Communities, Profile sahaja.
    // User / belum login: Recipes, Communities, Planner, Profile.
    val navigationItems = if (nutriBiteViewModel.isAdmin) {
        listOf(
            NutriBiteScreen.Recipes,
            NutriBiteScreen.Communities,
            NutriBiteScreen.Profile
        )
    } else {
        listOf(
            NutriBiteScreen.Recipes,
            NutriBiteScreen.Communities,
            NutriBiteScreen.Planner,
            NutriBiteScreen.Profile
        )
    }

    // Menentukan sama ada Bottom Navigation perlu dipaparkan kat mana
    // Bottom Navigation hanya dipaparkan kat main screens dalam navigationItems
    val showBottomBar = navigationItems.any { it.name == currentRoute }

    Scaffold(

        // bottomBar digunakan untuk meletakkan NavigationBar di bawah.
        bottomBar = {

            // Bottom Navigation hanya dipaparkan bila showBottomBar adalah true.
            if (showBottomBar) {

                NavigationBar {

                    // forEach digunakan untuk mengulang setiap screen yang ada dalam navigationItems
                    navigationItems.forEach { screen ->

                        // Mengambil tajuk daripada strings.xml.
                        val label = stringResource(screen.title)

                        // Menentukan icon yang sesuai untuk setiap screen.
                        val icon = when (screen) {
                            NutriBiteScreen.Recipes -> Icons.Default.Home
                            NutriBiteScreen.Communities -> Icons.Default.Groups
                            NutriBiteScreen.Planner -> Icons.Default.CalendarMonth
                            NutriBiteScreen.Profile -> Icons.Default.Person
                            else -> Icons.Default.Home
                        }

                        NavigationBarItem(

                            // Menentukan tab yang sedang dipilih.
                            selected = currentRoute == screen.name,

                            // Pindah ke screen yang dipilih bila user tekan tab
                            onClick = {
                                // Navigate hanya jika bukan screen yang sedang dibuka.
                                if (currentRoute != screen.name) {
                                    navController.navigate(screen.name)
                                }
                            },

                            // Memaparkan icon bagi setiap tab.
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label
                                )
                            },

                            // Memaparkan nama tab di bawah icon.
                            label = {
                                Text(label)
                            }
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        // Menentukan screen yang perlu dipaparkan berdasarkan route yang tengah aktif
        NavHost(

            // Untuk mengurus navigation.
            navController = navController,

            // Screen pertama yang dipaparkan apabila apps bukak.
            startDestination = NutriBiteScreen.Recipes.name,
            modifier = Modifier.padding(innerPadding)
        ) {

            // ==========================================
            // SCREEN 1: RECIPES / HOME
            // ==========================================
            composable(NutriBiteScreen.Recipes.name) {

                //Panggil HomeScreen
                HomeScreen(
                    // Menghantar ViewModel kepada HomeScreen
                    viewModel = nutriBiteViewModel,

                    // Menyimpan resipi yang dipilih dalam ViewModel bila user pilih resipi
                    onRecipeClick = { recipe ->
                        nutriBiteViewModel.selectRecipe(recipe)

                        // Membuka Recipe Details Screen
                        navController.navigate(
                            NutriBiteScreen.RecipeDetails.name
                        )
                    },

                    // Membuka Saved Recipes Screen bila user tekan favourite icon
                    onSavedClick = {
                        navController.navigate(
                            NutriBiteScreen.SavedRecipes.name
                        )
                    }
                )
            }

            // ==========================================
            // SCREEN 2: COMMUNITIES
            // ==========================================
            composable(NutriBiteScreen.Communities.name) {

                // Panggil CommunitiesScreen.
                CommunitiesScreen(
                    // Menghantar ViewModel yang sama kepada CommunitiesScreen
                    viewModel = nutriBiteViewModel
                )
            }

            // ==========================================
            // SCREEN 3: MEAL PLANNER
            // ==========================================
            composable(NutriBiteScreen.Planner.name) {

                // Panggil PlannerScreen.
                PlannerScreen(

                    // Menghantar ViewModel yang sama kepada PlannerScreen
                    viewModel = nutriBiteViewModel,

                    // Menyimpan resipi yang dipilih dalam ViewModel bila user pilih resipi
                    onRecipeClick = { recipe ->
                        nutriBiteViewModel.selectRecipe(recipe)

                        // Membuka Recipe Details Screen
                        navController.navigate(
                            NutriBiteScreen.RecipeDetails.name
                        )
                    }
                )
            }


            // ==========================================
            // SCREEN 4: PROFILE
            // ==========================================
            composable(NutriBiteScreen.Profile.name) {

                ProfileScreen(
                    viewModel = nutriBiteViewModel,

                    // Membuka Login Screen.
                    onLoginClick = {
                        navController.navigate(
                            NutriBiteScreen.Login.name
                        )
                    }
                )
            }


            // ==========================================
            // SCREEN 5: RECIPE DETAILS
            // ==========================================
            composable(NutriBiteScreen.RecipeDetails.name) {

                // Panggil RecipeDetailsScreen
                RecipeDetailsScreen(

                    // Menghantar ViewModel yang sama kepada RecipeDetailsScreen
                    viewModel = nutriBiteViewModel,

                    // Kembali kepada screen sebelumnya bila user tekan back
                    onBack = {
                        navController.navigateUp()
                    },

                    // Membuka Saved Recipes Screen bila user tekan favourite
                    onSavedClick = {
                        navController.navigate(
                            NutriBiteScreen.SavedRecipes.name
                        )
                    }
                )
            }


            // ==========================================
            // SCREEN 6: SAVED RECIPES
            // ==========================================

            composable(NutriBiteScreen.SavedRecipes.name) {

                // Panggil SavedRecipesScreen
                SavedRecipesScreen(

                    // Menghantar ViewModel yang sama kepada SavedRecipesScreen
                    viewModel = nutriBiteViewModel,

                    // Kembali kepada screen sebelumnya bila user tekan back
                    onBack = {
                        navController.navigateUp()
                    },

                    // Menyimpan resipi yang dipilih dalam ViewModel bila user pilih resipi
                    onRecipeClick = { recipe ->
                        nutriBiteViewModel.selectRecipe(recipe)

                        // Membuka Recipe Details Screen
                        navController.navigate(
                            NutriBiteScreen.RecipeDetails.name
                        )
                    },

                    // Membuka Communities berdasarkan post yang dipilih
                    onCommunityClick = { post ->
                        // Menyimpan ID community post yang dipilih dalam ViewModel
                        nutriBiteViewModel.selectCommunityPost(post.id)

                        // Membuka Communities Screen
                        navController.navigate(
                            NutriBiteScreen.Communities.name
                        )
                    }
                )
            }


            // ==========================================
            // SCREEN 7: LOGIN
            // ==========================================
            composable(NutriBiteScreen.Login.name) {

                LoginScreen(
                    viewModel = nutriBiteViewModel,

                    // Selepas login berjaya,
                    // kembali ke Profile Screen.
                    onLoginSuccess = {
                        navController.navigateUp()
                    },

                    // Membuka Sign Up Screen (untuk user sahaja).
                    onSignUpClick = {
                        navController.navigate(
                            NutriBiteScreen.SignUp.name
                        )
                    },

                    // Kembali ke Profile tanpa login.
                    onBack = {
                        navController.navigateUp()
                    }
                )
            }


            // ==========================================
            // SCREEN 8: SIGN UP (USER SAHAJA)
            // ==========================================
            composable(NutriBiteScreen.SignUp.name) {

                SignUpScreen(
                    viewModel = nutriBiteViewModel,

                    // Selepas sign up berjaya,
                    // kembali ke Login Screen untuk login.
                    onSignUpSuccess = {
                        navController.navigateUp()
                    },

                    // Kembali ke Login Screen.
                    onBack = {
                        navController.navigateUp()
                    }
                )
            }

        }
    }
}







@Preview(showBackground = true)
@Composable
fun PreviewNutriBiteApp() {
    A216805_RIMANIZA_PROJECT1Theme {
        NutriBiteApp()
    }
}