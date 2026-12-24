package com.example.a216805_rimaniza_project1

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// Composable utama untuk memaparkan semua  saved resipi
@Composable
fun SavedRecipesScreen(
    viewModel: NutriBiteViewModel,
    onBack: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    onCommunityClick: (CommunityPost) -> Unit
) {

    // Mendapatkan senarai resipi daripada ViewModel.
    val savedRecipes = viewModel.savedRecipes

    // Mendapatkan community recipes yang telah difavourite.
    val favouriteCommunityPosts = viewModel.favouriteCommunityPosts

    // Mengira jumlah keseluruhan Favourite.
    val totalFavourites =
        savedRecipes.size + favouriteCommunityPosts.size

    // Menyusun semua komponen Favourite Screen secara menegak
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        // =====================================================
        // SECTION 1: HEADER
        // =====================================================

        //paparkan icon dan teks bersebelahan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            //Icon back
            // Membolehkan pengguna kembali ke screen sebelumnya.
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(8.dp))

            Column {

                Text(
                    text = "My Saved Recipes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Your favourite healthy recipes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // =====================================================
        // SECTION 2: FAVOURITE SUMMARY
        // =====================================================

        //card untuk paparkan total saved recipi
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            //susun icon dan teks bersebelahan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                //icon favourite
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(35.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(Modifier.width(14.dp))

                //paparkan teks secara menegak
                Column {

                    Text(
                        text = "$totalFavourites Saved Recipes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "All your saved recipes in one place",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // =====================================================
        // SECTION 3: FAVOURITE COLLECTION
        // =====================================================

        Text(
            text = "Your Collection",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(14.dp))

        // Memeriksa sama ada terdapat Favourite.
        if (
            savedRecipes.isEmpty() &&
            favouriteCommunityPosts.isEmpty()
        ) {

            // Memaparkan mesej jika tiada Favourite secara menegak
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                //icon favourite
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "No Saved Recipes Yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Save your favourite recipes to see them here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            // Memaparkan kedua-dua jenis Favourite dalam satu senarai.
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {

                // =================================================
                // HOME SCREEN FAVOURITES
                // =================================================

                // Mengulangi setiap resipi yang telah disimpan.
                items(
                    items = savedRecipes,
                    // Menggunakan tajuk resipi sebagai pengenalan item.
                    key = { "recipe_${it.title}" }
                ) { recipe ->

                    // Paparkan saved recipi dalam card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        //pastikan gambar dan teks bersebelahan
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Memaparkan gambar resipi.
                            GalleryImage(
                                uri = recipe.imageUri,
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            Spacer(Modifier.width(10.dp))

                            // Memaparkan maklumat resipi secara menegak
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {

                                Text(
                                    text = recipe.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = recipe.duration,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = "${recipe.calories} kcal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                // Membuka Recipe Details Screen
                                TextButton(
                                    onClick = {
                                        // Menyimpan resipi yang dipilih dalam ViewModel.
                                        viewModel.selectRecipe(recipe)
                                        // Menjalankan callback untuk membuka Recipe Details Screen
                                        onRecipeClick(recipe)
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.height(25.dp)
                                ) {

                                    Text(
                                        text = "View Recipe",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            // Membuang resipi daripada Favourite.
                            IconButton(
                                onClick = {
                                    // Memanggil ViewModel untuk membuang resipi.
                                    viewModel.removeRecipe(recipe)
                                }
                            ) {

                                //Icon delete
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Saved",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // =================================================
                // COMMUNITY FAVOURITES
                // =================================================

                // Mengulangi setiap community post yang telah difavourite.
                items(
                    items = favouriteCommunityPosts,
                    // Menggunakan ID unik bagi mengenal pasti setiap community post.
                    key = { "community_${it.id}" }
                ) { post ->

                    // Paparkan Community Favourite card
                    CommunityFavouriteCard(
                        post = post,

                        // Membuang status Favourite.
                        onFavouriteClick = {
                            viewModel.toggleFavouritePost(post.id)
                        },

                        // Kembali ke Communities Screen.
                        onViewClick = {
                            onCommunityClick(post)
                        }
                    )
                }
            }
        }
    }
}


// =====================================================
// COMMUNITY FAVOURITE CARD
// =====================================================

// Composable untuk membina kad bagi community recipe yang disimpan.
@Composable
fun CommunityFavouriteCard(
    post: CommunityPost,
    onFavouriteClick: () -> Unit,
    onViewClick: () -> Unit
) {

    // STATE MANAGEMENT:
    // Mengawal keadaan kad sama ada terbuka atau tertutup.
    // remember(post.id) menyimpan state berdasarkan ID setiap post.
    var expanded by remember(post.id) {
        mutableStateOf(false)
    }

    // Paparkan Community Favourite dalam card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        //susun elemen secara menegak
        Column {

            // Menyusun gambar, maklumat dan ikon Delete bersebelahan
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Memaparkan gambar community recipe.
                // Kalau post ada gambar galeri, guna GalleryImage. Kalau tak, guna drawable.
                if (post.imageUri != null) {
                    GalleryImage(
                        uri = post.imageUri,
                        contentDescription = post.title,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Image(
                        painter = painterResource(post.imageRes),
                        contentDescription = post.title,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Memaparkan maklumat community recipe secara menegak
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {

                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = post.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${post.calories} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Membuka Communities Screen apabila ditekan.
                    TextButton(
                        onClick = onViewClick,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(25.dp)
                    ) {

                        Text(
                            text = "View Recipe",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Membuang community recipe daripada Favourite.
                IconButton(
                    onClick = onFavouriteClick
                ) {

                    //Icon favourite
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove Saved",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }


        }
    }
}

