package com.example.a216805_rimaniza_project1

import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp

//Paparkan Home Screen (Recipes Screen)
@Composable
fun HomeScreen(
    viewModel: NutriBiteViewModel,
    onRecipeClick: (Recipe) -> Unit,
    onSavedClick: () -> Unit
) {

    // STATE HOISTING:
    // State searchText disimpan dalam parent composable HomeScreen.
    // Parent mengawal teks carian pengguna dan menghantarnya kepada SearchBox.
    var searchText by remember {
        mutableStateOf("")
    }

    // Menyimpan mesej yang akan dipaparkan selepas pengguna membuat carian.
    var searchMessage by remember {
        mutableStateOf("")
    }

    // Menyimpan semua resipi yang sepadan dengan carian pengguna.
    var searchResults by remember {
        mutableStateOf<List<Recipe>>(emptyList())
    }

    // Mendapatkan keseluruhan senarai resipi daripada NutriBiteViewModel.
    val recipes = viewModel.recipes

    // Mengawal paparan borang Add Recipe (admin sahaja).
    var showAddRecipeDialog by remember {
        mutableStateOf(false)
    }

    // Menyusun semua komponen Home Screen secara menegak.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Memaparkan header dan ikon Favourite.
        // onSavedClick hubungkan ikon Favourite dengan Saved Recipes screen
        HeaderSection(
            onSavedClick = onSavedClick,
            // Admin tiada Saved Recipes, jadi ikon Favourite disembunyikan.
            showSavedButton = !viewModel.isAdmin
        )

        // Memaparkan SearchBox dan menghantar state kepada child composable.
        SearchBox(
            searchText = searchText,

            // Mengemas kini teks carian apabila pengguna menaip.
            onSearchTextChange = { newText ->
                searchText = newText
            },

            // Menghantar mesej hasil carian kepada SearchBox.
            searchMessage = searchMessage,

            // Mengawal tindakan apabila butang Search ditekan.
            onSearchClick = {

                if (searchText.isBlank()) {

                    // Memaparkan mesej jika input carian kosong.
                    searchResults = emptyList()
                    searchMessage = "Please enter a recipe name."

                } else {

                    // Mencari resipi berdasarkan nama makanan
                    val matchedRecipes = recipes.filter {
                        it.title.contains(
                            searchText.trim(),
                            ignoreCase = true
                        )
                    }

                    // Menyimpan hasil carian.
                    searchResults = matchedRecipes

                    // Memaparkan mesej berdasarkan keputusan carian.
                    searchMessage = if (matchedRecipes.isNotEmpty()) {
                        "Found ${matchedRecipes.size} ${searchText.trim()}."
                    } else {
                        "Recipe not found."
                    }
                }
            },

            // Mengosongkan semua maklumat carian apabila Cancel ditekan.
            onCancelSearch = {
                searchText = ""
                searchMessage = ""
                searchResults = emptyList()
            }
        )

        // Button Add Recipe hanya untuk admin.
        if (viewModel.isAdmin) {
            Button(
                onClick = {
                    showAddRecipeDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Add Recipe")
            }
        }

        // Memaparkan hasil carian jika terdapat resipi yang sepadan.
        if (searchResults.isNotEmpty()) {

            //Memamparkan hasil carian secara menegak (kad recipe, text, result message)
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // Membahagikan hasil carian kepada dua kad setiap baris.
                searchResults.chunked(2).forEach { rowRecipes ->

                    //Memamparkan recipe bersebelahan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {

                        rowRecipes.forEach { recipe ->

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.TopCenter
                            ) {

                                // Memaparkan kad hasil carian.
                                SearchResultCard(
                                    recipe = recipe,
                                    // Apabila View ditekan, Recipe Details screen akan dibuka based on recipe yang dipilih
                                    //Menyimpan resipi yang dipilih dalam ViewModel.
                                    onViewClick = {
                                        viewModel.selectRecipe(recipe)
                                        //Menjalankan callback untuk navigate ke Recipe Details.
                                        onRecipeClick(recipe)
                                    }
                                )
                            }
                        }

                        // Mengekalkan susunan dua kolum untuk baris terakhir.
                        if (rowRecipes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

        } else if (searchMessage.isEmpty() && recipes.isEmpty()) {

            // Memaparkan mesej apabila belum ada resipi.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No Recipes Yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (viewModel.isAdmin) {
                        "Tap Add Recipe to create the first recipe."
                    } else {
                        "Delicious recipes are on the way. Check back soon!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else if (searchMessage.isEmpty()) {

            // Mendapatkan Highlighted Meal yang dipilih oleh admin.
            // null jika admin belum pilih, jadi Highlight Meal tidak dipaparkan.
            val highlightRecipe = viewModel.highlightedRecipe

            // Memastikan Highlight Meal hanya dipaparkan jika resipi dijumpai.
            if (highlightRecipe != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    //Memberikan kesan bayang supaya kad nampak realistik.
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    //Memaparkan maklumat Highlight Meal.
                    HighlightMeal(
                        recipe = highlightRecipe,
                        // Apabila View ditekan, Recipe Details screen akan dibuka.
                        //Menyimpan highlight resipi yang dipilih dalam ViewModel.
                        onViewClick = {
                            viewModel.selectRecipe(highlightRecipe)
                            // Menjalankan callback untuk navigate ke Recipe Details.
                            onRecipeClick(highlightRecipe)
                        }
                    )
                }
            }

            // Memaparkan semua resipi dalam dua kolum.
            MealGrid(
                recipes = recipes,
                // Apabila View ditekan, Recipe Details screen akan dibuka based on recipe yang dipilih
                //Menyimpan resipi yang dipilih dalam ViewModel.
                onRecipeClick = { recipe ->
                    viewModel.selectRecipe(recipe)
                    // Menjalankan callback untuk navigate ke Recipe Details.
                    onRecipeClick(recipe)
                }
            )
        }
    }

    // Memaparkan borang Add Recipe apabila admin tekan Add Recipe.
    if (showAddRecipeDialog) {
        RecipeFormDialog(
            recipe = null,
            onDismiss = {
                showAddRecipeDialog = false
            },
            onSave = { newRecipe ->
                // Simpan resipi baharu dalam ViewModel.
                viewModel.addRecipe(newRecipe)
                showAddRecipeDialog = false
            }
        )
    }
}

@Composable
fun HeaderSection(
    onSavedClick: () -> Unit,
    showSavedButton: Boolean = true
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(32.dp))

        //Bahagian tengah yang ada logo dan teks nutribite dan slogan
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                //logo
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "NutriBite Logo",
                    modifier = Modifier.size(32.dp)
                )

                //space between logo and teks nutribite
                Spacer(modifier = Modifier.width(8.dp))

                //teks nutribite
                Text(
                    text = "NutriBite",
                    // Gunakan gaya header daripada Material Theme
                    style = MaterialTheme.typography.headlineLarge,
                    // Gunakan warna primary daripada Material Theme
                    color = MaterialTheme.colorScheme.primary
                )
            }

            //slogan
            Text(
                text = "Smart meals, better life!",

                // Gunakan gaya teks body daripada Material Theme
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = FontStyle.Italic
                ),

                // Gunakan warna secondary daripada Material Theme
                color = MaterialTheme.colorScheme.secondary
            )

            // no matrix
            Text(
                text = "Matric No: A216805",

                // Gunakan gaya teks body daripada Material Theme
                style = MaterialTheme.typography.bodySmall,

                // Gunakan warna secondary daripada Material Theme
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (showSavedButton) {
            //Icon Button
            IconButton(
                onClick = onSavedClick,
                modifier = Modifier.size(32.dp)
            ) {
                //Favourite Icon
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favourite",
                    tint = Color.Red
                )
            }
        } else {
            // Ruang kosong supaya logo kekal di tengah.
            Spacer(modifier = Modifier.width(32.dp))
        }
    }
}








@Composable
fun HighlightMeal(
    recipe: Recipe,
    onViewClick: () -> Unit
) {

    // Simpan keadaan penerangan sama ada terbuka atau tertutup.
    var expanded by remember {
        mutableStateOf(false)
    }

    // Susun gambar dan penerangan secara menegak.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {

        // Highlight Meal punya Box.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .border(
                    2.dp,
                    MaterialTheme.colorScheme.outline
                )
        ) {

            // Memaparkan gambar Highlight Meal.
            GalleryImage(
                uri = recipe.imageUri,
                contentDescription = recipe.title,
                modifier = Modifier.fillMaxSize()
            )

            // Maklumat makanan.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.8f
                        )
                    )
                    .padding(8.dp)
            ) {

                Text(
                    text = "Chef's Pick!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                // Mengambil nama makanan daripada Recipe.
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                // Memaparkan duration dan rating daripada Recipe.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = recipe.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = "·",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFA000),
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = recipe.rating,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFA000)
                    )

                    // Ikon untuk membuka atau menutup penerangan.
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Filled.ExpandLess
                        } else {
                            Icons.Filled.ExpandMore
                        },
                        contentDescription = if (expanded) {
                            "Hide description"
                        } else {
                            "Show description"
                        },
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable {
                                expanded = !expanded
                            }
                    )
                }
            }

            // Button View.
            Button(
                onClick = onViewClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .width(100.dp)
                    .height(32.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.7f
                    ),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {

                Text(
                    text = "View",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Memaparkan penerangan Salad apabila kad dibuka.
        if (expanded) {

            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }
    }
}







@Composable
fun SearchResultCard(
    recipe: Recipe,
    onViewClick: () -> Unit
) {

    // Simpan keadaan hasil carian sama ada terbuka atau tertutup
    var expanded by remember {
        mutableStateOf(false)
    }

    // Mendapatkan penerangan terus daripada Recipe Data Class.
    val description = recipe.description

    // Balut hasil carian dalam Material Card
    Card(
        modifier = Modifier
            .width(170.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        // Susun maklumat makanan secara menegak
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Kotak gambar dan button View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp
                        )
                    )
            ) {

                // Paparkan gambar makanan
                GalleryImage(
                    uri = recipe.imageUri,
                    contentDescription = "${recipe.title} image",
                    modifier = Modifier.fillMaxSize()
                )

                // Button View di atas gambar
                Button(
                    onClick = onViewClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                        .width(120.dp)
                        .height(32.dp),
                    shape = RoundedCornerShape(8.dp),

                    // Gunakan warna primary container daripada Material Theme
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                            alpha = 0.7f
                        ), //button
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer //teks
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
                ) {
                    Text(
                        text = "View",
                        // Gunakan gaya label daripada Material Theme
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Jarak antara gambar dengan maklumat makanan
            Spacer(modifier = Modifier.height(8.dp))

            // Nama makanan
            Text(
                text = recipe.title,
                // Gunakan gaya title daripada Material Theme
                style = MaterialTheme.typography.titleMedium,
                // Gunakan warna primary daripada Material Theme
                color = MaterialTheme.colorScheme.primary
            )

            // duration dan rating
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = recipe.duration,
                    // Gunakan gaya teks body daripada Material theme
                    style = MaterialTheme.typography.bodySmall,
                    // Gunakan warna onSurface daripada Material theme
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Ikon bintang
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFA000),
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = recipe.rating,
                    // Gunakan gaya label daripada Material theme
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFA000)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Ikon anak panah untuk membuka atau menutup penerangan
                IconButton(
                    onClick = {
                        // Tukar keadaan hasil carian apabila ikon ditekan
                        expanded = !expanded
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Filled.ExpandLess
                        } else {
                            Icons.Filled.ExpandMore
                        },
                        contentDescription = if (expanded) {
                            "Hide description"
                        } else {
                            "Show description"
                        },
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Paparkan maklumat tambahan apabila kad dibuka
            if (expanded) {
                Text(
                    text = description,

                    // Gunakan gaya body daripada Material Theme
                    style = MaterialTheme.typography.bodySmall,

                    // Gunakan warna onSurface daripada Material theme
                    color = MaterialTheme.colorScheme.onSurface,

                    // Berikan ruang supaya penerangan mudah dibaca
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                )
            }
        }
    }
}



@Composable
fun MealGrid(
    recipes: List<Recipe>,
    onRecipeClick: (Recipe) -> Unit
) {

    // Menyusun semua kad makanan secara menegak.
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Membahagikan senarai resipi kepada dua kad setiap baris.
        recipes.chunked(2).forEach { rowRecipes ->

            // Menyusun dua kad makanan secara mendatar.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // Memaparkan setiap resipi dalam baris tersebut.
                rowRecipes.forEach { recipe ->

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        // Memaparkan kad makanan berdasarkan data ViewModel.
                        MealCard(
                            imageUri = recipe.imageUri,
                            title = recipe.title,
                            duration = recipe.duration,
                            rating = recipe.rating,
                            description = recipe.description,

                            // Membuka Recipe Details apabila View ditekan.
                            onViewClick = {
                                onRecipeClick(recipe)
                            }
                        )
                    }
                }

                // Mengekalkan susunan dua kolum jika kad terakhir tiada pasangan.
                if (rowRecipes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}


@Composable
fun MealCard(
    imageUri: Uri?,
    title: String,
    duration: String,
    rating: String,
    description: String,
    onViewClick: () -> Unit
) {

    // Simpan keadaan kad sama ada terbuka atau tertutup
    var expanded by remember {
        mutableStateOf(false)
    }

    // Balut maklumat makanan dalam Card yang boleh ditekan
    Card(
        modifier = Modifier
            .width(170.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        // Susun maklumat makanan secara menegak
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //supaya button boleh overlap dengan gambar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp
                        )
                    )
            ){

                // Gambar makanan
                GalleryImage(
                    uri = imageUri,
                    contentDescription = "$title image",
                    modifier = Modifier.fillMaxSize()
                )

                //button view
                Button(
                    onClick = onViewClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter) //tengah
                        .padding(8.dp)
                        .width(120.dp)
                        .height(32.dp),
                    shape = RoundedCornerShape(8.dp), //bagi bulat

                    // Gunakan warna primary container daripada Material Theme
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                            alpha = 0.7f
                        ),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(
                        text = "View",
                        // Gunakan gaya label daripada Material theme
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            //space between maklumat
            Spacer(modifier = Modifier.height(8.dp))

            //text nama makanan
            Text(
                text = title,
                // Gunakan gaya title daripada Material Theme
                style = MaterialTheme.typography.titleMedium,
                // Gunakan warna primary daripada Material Theme
                color = MaterialTheme.colorScheme.primary
            )

            //teks durasi dan rating
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = duration,
                    // Gunakan gaya teks body daripada Material theme
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(5.dp))

                //icon bintang
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFA000),
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = rating,
                    // Gunakan gaya label daripada Material theme
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFA000)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Ikon anak panah untuk membuka atau menutup penerangan
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.ExpandLess
                    } else {
                        Icons.Filled.ExpandMore
                    },
                    contentDescription = if (expanded) {
                        "Hide description"
                    } else {
                        "Show description"
                    },
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            // Tukar keadaan kad apabila ikon ditekan
                            expanded = !expanded
                        }
                )
            }

            // Paparkan maklumat tambahan apabila kad dibuka
            if (expanded) {
                Text(
                    text = description,
                    // Gunakan gaya body daripada Material Theme
                    style = MaterialTheme.typography.bodySmall,
                    // Gunakan warna onSurface daripada Material theme
                    color = MaterialTheme.colorScheme.onSurface,
                    // Berikan ruang supaya penerangan mudah dibaca
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}






@Composable
fun SearchBox(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    searchMessage: String,
    onSearchClick: () -> Unit,
    onCancelSearch: () -> Unit
){

    // Susun textfield and mesej menegak.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // untuk textfield dan button bersebelahan.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically, //centerkan textfield and button
            horizontalArrangement = Arrangement.spacedBy(4.dp) //space between textfield dan button
        ) {

            // TextField untuk user input nama makanan.
            TextField(

                // Paparkan nilai input yang disimpan dalam searchText.
                value = searchText,

                // State Hoisting: hantar input baharu kepada parent.
                onValueChange = { newText ->
                    onSearchTextChange(newText)
                },

                //placeholder before pengguna taip input (nak bagitahu user boleh search)
                placeholder = {
                    Text(
                        text = "Search...",
                        // Gunakan gaya teks body daripada Material theme
                        style = MaterialTheme.typography.bodyMedium
                    )
                },

                // Gunakan gaya teks body daripada Material theme
                textStyle = MaterialTheme.typography.bodyMedium,

                // Icon Search di sebelah kiri.
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                },

                // untuk textfield guna ruang yang tersedia.
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            // Button
            Button(
                // State Hoisting: parent kawal action.
                onClick = onSearchClick,

                // bagi tinggi button dengan TextField sama
                modifier = Modifier.height(56.dp),

                // Bucu sedikit melengkung
                shape = RoundedCornerShape(4.dp),


                // Gunakan warna button daripada Material Theme
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary, //button
                    contentColor = MaterialTheme.colorScheme.onPrimary  //text

                ),

                // Kurangkan ruang dalam button.
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                )
            ) {
                Text(
                    text = "Search",
                    // Gunakan gaya label daripada Material Theme
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Button Cancel di sebelah Search
            if (searchText.isNotEmpty() || searchMessage.isNotEmpty()) {
                Button(
                    onClick = onCancelSearch,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(4.dp),
                    // Gunakan warna secondary daripada Material theme
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary, //button
                        contentColor = MaterialTheme.colorScheme.onSecondary //teks
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = "Cancel",
                        // Gunakan gaya label daripada Material theme
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Paparkan mesej hasil carian di bawah.
        if (searchMessage.isNotEmpty()) {
            Text(
                text = searchMessage,
                // Gunakan gaya teks body daripada Material theme
                style = MaterialTheme.typography.bodyMedium,
                // Gunakan warna primary daripada Material theme
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
