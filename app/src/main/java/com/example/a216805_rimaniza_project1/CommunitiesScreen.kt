package com.example.a216805_rimaniza_project1

import android.graphics.BitmapFactory
import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp


// =====================================================
// SECTION 1: COMMUNITIES SCREEN
// =====================================================

// Composable untuk memaparkan communitties screen.
@Composable
fun CommunitiesScreen(
    viewModel: NutriBiteViewModel
) {

    // Mendapatkan semua community posts daripada ViewModel.
    val communityPosts = viewModel.communityPosts

    // Mendapatkan ID post yang dipilih daripada Favourite.
    val selectedPostId = viewModel.selectedCommunityPostId

    // Mengawal kedudukan scroll community posts.
    // rememberLazyListState mengekalkan kedudukan senarai semasa.
    val listState = rememberLazyListState()

    // Mencari dan scroll ke post yang dipilih daripada Favourite.
    // LaunchedEffect menjalankan proses apabila selectedPostId atau communityPosts berubah.
    LaunchedEffect(selectedPostId, communityPosts) {

        // Memeriksa sama ada terdapat post yang telah dipilih.
        if (selectedPostId != null) {

            // Mencari kedudukan post berdasarkan ID yang dipilih.
            val selectedIndex = communityPosts.indexOfFirst {
                it.id == selectedPostId
            }

            // kalau post tersebut wujud dalam senarai.
            if (selectedIndex != -1) {
                // Menggerakkan senarai ke post yang dipilih.
                listState.animateScrollToItem(selectedIndex)
                // Mengosongkan pilihan selepas post dijumpai.
                viewModel.clearSelectedCommunityPost()
            }
        }
    }

    // Mengawal paparan borang untuk menambah community post.
    var showAddPostDialog by remember {
        mutableStateOf(false)
    }

    // Mengawal mesej apabila pengguna belum login.
    var showLoginMessage by remember {
        mutableStateOf(false)
    }

    // Mengawal paparan mesej apabila pengguna cuba favourite community post tanpa login.
    var showFavouriteLoginDialog by remember {
        mutableStateOf(false)
    }

    // Menyusun semua komponen Communities Screen secara menegak.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        //Paparkan icon groups dan teks bersebelahan
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            //Untuk bekas ikon Groups.
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                //Icon groups
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(30.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            //Space between icon dan teks
            Spacer(Modifier.width(12.dp))

            //Paparkan teks secara menegak
            Column {

                Text(
                    text = "Communities",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Share healthy recipes with others",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Admin hanya boleh melihat post, jadi kad Share Recipe
        // hanya dipaparkan untuk user biasa.
        if (!viewModel.isAdmin) {

            // Kad untuk menggalakkan pengguna berkongsi resipi.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                //Paparkan teks dan button + bersebelahan
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    //Paparkan teks disusun menegak
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Share Your Recipe!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = "Inspire others with your healthy creations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    // Button untuk membuka borang community post baharu.
                    FilledTonalButton(
                        // Mengubah state showAddPostDialog kepada true untuk memaparkan borang kalau pengguna login
                        onClick = {
                            if (viewModel.isLoggedIn) {
                                showAddPostDialog = true
                            } else {
                                //kalau tak login keluar error mesej
                                showLoginMessage = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        //Icon +
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Recipe"
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

        }

        // Paparkan teks tajuk community posts.
        Text(
            text = "Explore Recipes",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(4.dp))

        // Paparkan teks description community posts.
        Text(
            text = "Discover delicious ideas from our community.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        // Memeriksa sama ada terdapat community posts.
        if (communityPosts.isEmpty()) {

            // Memaparkan mesej apabila tiada post tersedia.
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                //Paparkan ikon dan mesej secara menegak
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    //Icon Groups
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(55.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(14.dp))

                    //Teks tiada post tersedia
                    Text(
                        text = "No Recipes Yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(6.dp))

                    //Teks share recipes kalau tiada post tersedia
                    Text(
                        text = "Delicious recipes are on the way. Check back soon!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        } else {

            // Memaparkan semua community posts dalam bentuk senarai.
            // LazyColumn hanya memaparkan item yang diperlukan pada skrin.
            LazyColumn(
                // Menggunakan listState untuk mengawal kedudukan scroll.
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {

                // Mengulangi setiap community post daripada ViewModel.
                items(
                    items = communityPosts,
                    //Menggunakan ID unik bagi mengenal pasti setiap post.
                    key = { it.id }
                ) { post ->

                    // Memaparkan setiap post daripada ViewModel
                    CommunityPostCard(
                        post = post,
                        currentUsername = viewModel.profile?.username,

                        // Admin tidak boleh favourite post.
                        showFavourite = !viewModel.isAdmin,

                        // Menambah atau membuang resipi daripada Favourite.
                        onFavouriteClick = {

                            // Memeriksa sama ada pengguna sudah login.
                            if (viewModel.isLoggedIn) {

                                // Jika sudah login, boleh tambah atau
                                // buang community post daripada Favourite.
                                viewModel.toggleFavouritePost(post.id)

                            } else {

                                // Jika belum login, paparkan mesej
                                // yang meminta pengguna login dahulu.
                                showFavouriteLoginDialog = true
                            }
                        }
                    )
                }
            }
        }
    }

    // Paparkan mesej jika pengguna belum login.
    if (showLoginMessage) {
        AlertDialog(
            onDismissRequest = {
                showLoginMessage = false
            },
            title = {
                Text("Login Required")
            },
            text = {
                Text("Please login first to share your recipe.")
            },

            //button
            confirmButton = {
                TextButton(
                    onClick = {
                        showLoginMessage = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Memaparkan borang apabila pengguna mahu menambah post.
    if (showAddPostDialog) {

        // Memanggil dialog untuk memasukkan maklumat resipi baharu.
        AddCommunityPostDialog(

            // Menutup borang apabila Cancel ditekan.
            onDismiss = {
                showAddPostDialog = false
            },

            // Menghantar post baharu kepada ViewModel.
            onSubmit = { post ->
                viewModel.addCommunityPost(post)
                // Menutup dialog selepas post dihantar.
                showAddPostDialog = false
            }
        )
    }

    // Memaparkan mesej apabila pengguna cuba favourite community post tanpa login.
    if (showFavouriteLoginDialog) {

        AlertDialog(

            // Menutup dialog apabila pengguna menekan kawasan luar dialog.
            onDismissRequest = {
                showFavouriteLoginDialog = false
            },

            // Tajuk dialog.
            title = {
                Text("Login Required")
            },

            // Mesej meminta pengguna login dahulu.
            text = {
                Text(
                    "Please login first to add recipes to your favourites."
                )
            },

            // Button OK untuk menutup dialog.
            confirmButton = {
                TextButton(
                    onClick = {

                        // Menutup dialog apabila OK ditekan.
                        showFavouriteLoginDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}


// =====================================================
// SECTION 2: COMMUNITY POST CARD
// =====================================================

// Composable untuk membina satu kad Community Recipe.
@Composable
fun CommunityPostCard(
    post: CommunityPost,
    onFavouriteClick: () -> Unit,
    currentUsername: String?,
    showFavourite: Boolean = true
) {

    // Mengawal paparan Ingredients dan Instructions.
    // remember(post.id) menyimpan state berdasarkan ID setiap post.
    var isExpanded by remember(post.id) {
        mutableStateOf(false)
    }

    //Paparkan maklumat Resipi
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        // Menyusun semua kandungan kad secara menegak.
        Column(
            modifier = Modifier.padding(15.dp)
        ) {

            // Memaparkan icon dan teks nama pengguna bersebelahan
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    //icon groups
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "User",
                        modifier = Modifier
                            .padding(9.dp)
                            .size(25.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(Modifier.width(10.dp))

                //paparkan teks nama pengguna dan description secara menegak
                Column {

                    //text nama pengguna yang share recipe
                    Text(
                        text = post.username,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Shared a recipe",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Memaparkan gambar yang dipilih oleh pengguna.
            // Memeriksa sama ada post mempunyai imageUri.
            if (post.imageUri != null) {

                // Menggunakan GalleryImage untuk membaca gambar daripada Uri.
                GalleryImage(
                    uri = post.imageUri,
                    contentDescription = post.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                // Memaparkan gambar daripada drawable resources.
            } else if (post.imageRes != 0) {

                Image(
                    painter = painterResource(post.imageRes),
                    contentDescription = post.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

            } else {

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {

                    //paparkan icon gambar atas card
                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        //icon gambar kalau gambar takda
                        Icon(
                            imageVector = Icons.Default.ImageIcon,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Memaparkan teks tajuk resipi.
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(6.dp))

            // Memaparkan text penerangan resipi.
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // Memaparkan kalori, masa penyediaan dan ikon expand secara bersebalahan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Kotak Calories.
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    //paparkan text secara menegak
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "CALORIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = "${post.calories} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Kotak Preparation.
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {

                    //paparkan text secara menegak
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "PREPARATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = post.duration,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Ikon V
                IconButton(
                    onClick = {
                        isExpanded = !isExpanded
                    },
                    modifier = Modifier.size(36.dp)
                ) {

                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = if (isExpanded) {
                            "Hide Details"
                        } else {
                            "Show Details"
                        },
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Memaparkan maklumat penuh apabila isExpanded bernilai true.
            if (isExpanded) {

                // Paparkan text ingedients dan instructions secara menegak.
                Column {

                    Spacer(Modifier.height(14.dp))

                    //Garisan pemisah antara teks
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Spacer(Modifier.height(14.dp))

                    //teks ingredients
                    Text(
                        text = "Ingredients",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(8.dp))

                    post.ingredients.forEach { ingredient ->

                        //paparkan teks ingredients bersebelahan
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {

                            Text(
                                text = "•",
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = ingredient,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(17.dp))

                    // Memaparkan teks instruction
                    Text(
                        text = "Instructions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(9.dp))

                    post.instructions.forEachIndexed { index, instruction ->

                        //paparkan teks instructions bersebelahan
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.Top
                        ) {

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {

                                // Memaparkan nombor langkah bermula daripada 1.
                                Text(
                                    text = "${index + 1}",
                                    modifier = Modifier.padding(
                                        horizontal = 9.dp,
                                        vertical = 5.dp
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            Text(
                                text = instruction,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Favourite hanya dipaparkan untuk post pengguna lain,
            // dan tidak dipaparkan untuk admin.
            if (showFavourite && post.username != currentUsername) {

                // Garisan pemisah sebelum bahagian Favourite.
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Paparkan Button Favourite dan teks bersebelahan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    //Icon button
                    IconButton(
                        onClick = onFavouriteClick
                    ) {

                        // Menukar ikon berdasarkan status Favourite.
                        Icon(
                            imageVector = if (post.isFavourite) {
                                Icons.Default.Favorite //kalau favourite icon ada isi
                            } else {
                                Icons.Default.FavoriteBorder //kalau tak favourite icon border je
                            },
                            contentDescription = "Favourite",
                            // Menggunakan warna merah kalau Favourite dipilih.
                            tint = if (post.isFavourite) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    // teks saved recipe
                    Text(
                        text = "Saved Recipe",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.width(8.dp))
                }
            }
        }
    }
}


// =====================================================
// SECTION 3: GALLERY IMAGE
// =====================================================

// Composable untuk memaparkan gambar daripada galeri telefon.
// BitmapFactory membaca gambar melalui Uri.
// Uri? : jika tiada gambar (null), ikon gambar dipaparkan.
// Digunakan untuk gambar community post dan gambar resipi.
@Composable
fun GalleryImage(
    uri: Uri?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {

    // Mendapatkan context aplikasi untuk mengakses gambar daripada telefon.
    val context = LocalContext.current

    // Menukar gambar daripada Uri kepada Bitmap.
    // remember(uri) mengelakkan gambar diproses semula selagi Uri yang digunakan tidak berubah.
    val bitmap = remember(uri) {

        // runCatching mengendalikan kemungkinan ralat semasa membaca gambar.
        // Tiada gambar jika uri null.
        if (uri == null) return@remember null

        runCatching {

            // Membuka input stream berdasarkan Uri gambar.
            context.contentResolver
                .openInputStream(uri)
                ?.use { inputStream ->

                    // Menyahkod input stream kepada objek Bitmap.
                    BitmapFactory.decodeStream(inputStream)
                }

            // Mendapatkan null kalau proses membaca gambar gagal.
        }.getOrNull()
    }

    // Memaparkan gambar kalau berjaya dibaca.
    if (bitmap != null) {

        // Menggunakan Image untuk memaparkan Bitmap.
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )

    } else {

        // Memaparkan ikon image kalau gambar takleh baca
        Box(
            modifier = modifier.background(
                MaterialTheme.colorScheme.surfaceVariant
            ),
            contentAlignment = Alignment.Center
        ) {

            // icon image
            Icon(
                imageVector = Icons.Default.ImageIcon,
                contentDescription = "Image unavailable",
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


// =====================================================
// SECTION 4: ADD COMMUNITY POST DIALOG
// =====================================================

// Composable untuk membina borang bagi pengguna berkongsi resipi sendiri.
@Composable
fun AddCommunityPostDialog(
    onDismiss: () -> Unit,
    onSubmit: (CommunityPost) -> Unit
) {

    // Menyimpan tajuk resipi yang dimasukkan pengguna.
    var title by remember {
        mutableStateOf("")
    }

    // Menyimpan penerangan resipi.
    var caption by remember {
        mutableStateOf("")
    }

    // Menyimpan jumlah kalori resipi.
    var calories by remember {
        mutableStateOf("")
    }

    // Menyimpan tempoh penyediaan resipi.
    var duration by remember {
        mutableStateOf("")
    }

    // Menyimpan senarai bahan yang dimasukkan pengguna.
    var ingredientsText by remember {
        mutableStateOf("")
    }

    // Menyimpan langkah penyediaan resipi.
    var instructionsText by remember {
        mutableStateOf("")
    }

    // Menyimpan gambar yang dipilih daripada galeri.
    // Uri? membolehkan nilai gambar menjadi null jika tiada gambar dipilih.
    var selectedImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    // Membuka galeri telefon untuk memilih gambar.
    // rememberLauncherForActivityResult mengendalikan hasil daripada galeri.
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        // Menyimpan Uri gambar yang dipilih oleh pengguna.
        selectedImageUri = uri
    }

    // AlertDialog digunakan untuk memaparkan borang dalam bentuk dialog.
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,

        // Tajuk borang untuk menambah resipi.
        title = {

            Text(
                text = "Share Your Recipe",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },

        // Kandungan utama borang untuk memasukkan maklumat resipi.
        text = {

            // Membolehkan kandungan borang menatal jika terlalu panjang.
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Share your favourite healthy recipe with the community.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Textfield untuk membolehkan pengguna memilih gambar makanan.
                OutlinedButton(
                    onClick = {
                        // Membuka galeri dan hanya memaparkan fail berbentuk imej.
                        imagePicker.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    // Memaparkan ikon gambar as button
                    Icon(
                        imageVector = Icons.Default.ImageIcon,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Choose Food Image")
                }

                // Memaparkan preview gambar yang telah dipilih.
                // let hanya dijalankan jika selectedImageUri bukan null.
                selectedImageUri?.let { uri ->

                    GalleryImage(
                        uri = uri,
                        contentDescription = "Selected Food Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                // Textfield untuk input tajuk resipi.
                OutlinedTextField(
                    value = title,
                    // Mengemas kini tajuk apabila pengguna menaip.
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Recipe Name")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Textfield untuk input penerangan resipi.
                OutlinedTextField(
                    value = caption,
                    // Mengemas kini penerangan resipi.
                    onValueChange = {
                        caption = it
                    },
                    label = {
                        Text("Description")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2
                )

                // Textfield untuk input jumlah kalori.
                OutlinedTextField(
                    value = calories,
                    onValueChange = {
                        // Memastikan hanya nombor je boleh dimasukkan
                        if (it.all { char -> char.isDigit() }) {
                            calories = it
                        }
                    },
                    label = {
                        Text("Calories (kcal)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Textfield untuk input tempoh penyediaan.
                OutlinedTextField(
                    value = duration,
                    // Mengemas kini masa penyediaan resipi.
                    onValueChange = {
                        duration = it
                    },
                    label = {
                        Text("Preparation Time")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Textfield untuk input bahan resipi.
                // Setiap bahan perlu dipisahkan menggunakan koma.
                OutlinedTextField(
                    value = ingredientsText,
                    // Mengemas kini senarai bahan yang dimasukkan.
                    onValueChange = {
                        ingredientsText = it
                    },
                    label = {
                        Text("Ingredients (separate with commas)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )

                // Textfield untuk input langkah penyediaan resipi.
                // Setiap langkah perlu dipisahkan menggunakan koma.
                OutlinedTextField(
                    value = instructionsText,
                    // Mengemas kini langkah penyediaan resipi.
                    onValueChange = {
                        instructionsText = it
                    },
                    label = {
                        Text("Instructions (separate with commas)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )
            }
        },

        //button confirm untuk submit resipi
        confirmButton = {

            Button(
                onClick = {

                    // Membina objek CommunityPost berdasarkan input pengguna.
                    val newPost = CommunityPost(
                        id = 0,
                        username = "",
                        title = title.trim(),
                        caption = caption.trim(),
                        imageRes = 0,
                        imageUri = selectedImageUri,
                        calories = calories.toIntOrNull() ?: 0,
                        duration = duration.trim(),

                        // Menukar teks bahan kepada List<String>.
                        ingredients = ingredientsText
                            .split(",") // memisahkan bahan berdasarkan koma.
                            .map { it.trim() } //membuang ruang kosong.
                            .filter { it.isNotEmpty() }, //membuang item kosong.

                        // Menukar teks arahan kepada List<String>.
                        instructions = instructionsText
                            .split(",") // memisahkan bahan berdasarkan koma.
                            .map { it.trim() } //membuang ruang kosong.
                            .filter { it.isNotEmpty() }, //membuang item kosong.

                        // Resipi baharu tak dimasukkan ke Favourite.
                        isFavourite = false
                    )

                    // Menghantar post kepada CommunitiesScreen.
                    onSubmit(newPost)
                },

                // Button hanya aktif apabila semua maklumat telah diisi.
                enabled = title.isNotBlank() &&
                        caption.isNotBlank() &&
                        calories.isNotBlank() &&
                        duration.isNotBlank() &&
                        ingredientsText.isNotBlank() &&
                        instructionsText.isNotBlank() &&
                        selectedImageUri != null,

                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "Post Recipe",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },

        //button untuk membatalkan borang.
        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Cancel",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
