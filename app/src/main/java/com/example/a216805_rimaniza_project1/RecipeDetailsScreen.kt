package com.example.a216805_rimaniza_project1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import java.util.TimeZone
import java.util.Calendar

// Composable untuk memaparkan recipi details screen
@Composable
fun RecipeDetailsScreen(
    viewModel: NutriBiteViewModel,
    onBack: () -> Unit,
    onSavedClick: () -> Unit
) {

    // Mendapatkan maklumat resipi yang telah dipilih oleh user daripada ViewModel.
    val recipe = viewModel.selectedRecipe

    // Mengawal paparan mesej apabila pengguna cuba menyimpan resipi atau menambah ke Planner tanpa login.
    var showLoginRequiredDialog by remember {
        mutableStateOf(false)
    }

    // Mengawal paparan AlertDialog Edit Recipe (admin sahaja).
    var showEditDialog by remember {
        mutableStateOf(false)
    }

    // Paparkan elemen secara menegak.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Paparkan button back dan tajuk bersebelahan
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Membolehkan pengguna kembali ke screen sebelumnya.
            IconButton(onClick = onBack) {
                //Icon back
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Recipe Details",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // Memeriksa sama ada terdapat resipi yang telah dipilih.
        if (recipe != null) {

            // Memaparkan gambar bagi resipi yang dipilih.
            GalleryImage(
                uri = recipe.imageUri,
                contentDescription = recipe.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            // Memaparkan nama resipi.
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineMedium
            )

            // Memaparkan masa, rating dan kalori dalam card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                //paparkan elemen bersebalahan (masa, rating dan kalori)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    // Memaparkan Icon dan teks secara menegak
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        //icon time
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = "Cooking Time"
                        )

                        Text(recipe.duration)

                        Text("Cooking Time")
                    }

                    // Memaparkan Icon dan teks secara menegak
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        //icon star
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating"
                        )

                        Text(recipe.rating)

                        Text("Rating")
                    }

                    // Memaparkan Icon dan teks secara menegak
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        //Icon api
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = "Calories"
                        )

                        // Memaparkan jumlah kalori daripada objek Recipe.
                        Text("${recipe.calories}")

                        Text("Calories")
                    }
                }
            }

            // Memaparkan penerangan resipi.
            Text(
                text = "About This Recipe",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodyLarge
            )

            // Garisan pemisah antara penerangan dan senarai ingredients
            HorizontalDivider()

            // Memaparkan senarai ingredients yang diperlukan.
            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.titleLarge
            )

            // Mengulangi setiap ingredients daripada senarai ingredients.
            recipe.ingredients.forEach { ingredient ->

                //paparkan ingredients bersebelahan
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = ingredient,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Garisan pemisah antara senarai ingredients dan instructions
            HorizontalDivider()

            // Memaparkan instructions
            Text(
                text = "Cooking Instructions",
                style = MaterialTheme.typography.titleLarge
            )

            // Mengulangi setiap instructions berserta nombor.
            recipe.instructions.forEachIndexed { index, instruction ->

                //paparkan nombor dan instructions bersebelahan
                Row(
                    verticalAlignment = Alignment.Top
                ) {

                    // Memaparkan nombor bagi setiap langkah.
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        // Memaparkan nombor langkah bermula daripada 1.
                        Text(
                            text = "${index + 1}",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = instruction,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Garisan pemisah antara instructions dan button saved recipes
            HorizontalDivider()

            // =================================================
            // ADMIN: butang Edit dan Delete
            // =================================================
            if (viewModel.isAdmin) {

                // Memeriksa sama ada resipi ini sudah menjadi Highlighted Meal.
                val isHighlighted = viewModel.isHighlighted(recipe)

                // Button untuk set atau buang Highlighted Meal.
                FilledTonalButton(
                    onClick = {
                        if (isHighlighted) {
                            viewModel.clearHighlightedRecipe()
                        } else {
                            viewModel.setHighlightedRecipe(recipe)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (isHighlighted) "Remove from Highlighted Meal"
                        else "Set as Highlighted Meal"
                    )
                }

                // Button Edit membuka AlertDialog untuk edit resipi.
                Button(
                    onClick = {
                        showEditDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Edit Recipe")
                }

                // Button Delete terus membuang resipi dan kembali ke screen sebelumnya.
                OutlinedButton(
                    onClick = {
                        viewModel.deleteRecipe(recipe)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Delete Recipe")
                }

            } else {

                // =================================================
                // USER: Save Recipe dan Add to Planner
                // =================================================

                // Memeriksa sama ada resipi sudah disimpan dalam Saved Recipes.
                val isSaved = viewModel.isSaved(recipe)

                // Button untuk menyimpan resipi ke dalam Saved Recipes.
                Button(
                    onClick = {

                        // Memeriksa sama ada pengguna sudah login.
                        if (viewModel.isLoggedIn) {

                            // Jika sudah login, barulah boleh simpan resipi ke dalam ViewModel.
                            viewModel.saveRecipe(recipe)

                        } else {

                            // Jika belum login, paparkan dialog perlu login.
                            showLoginRequiredDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),

                    // Button tidak boleh ditekan kalau resipi dah disimpan.
                    enabled = !isSaved,
                    shape = RoundedCornerShape(12.dp)
                ) {

                    //icon favourite
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (isSaved) "Recipe Saved"
                        else "Save Recipe"
                    )
                }


                // Menyimpan tarikh yang dipilih oleh pengguna.
                var selectedPlannerDate by remember {
                    mutableStateOf(
                        SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                        ).format(Date())
                    )
                }

                // Mengawal paparan Date Picker.
                var showDatePicker by remember {
                    mutableStateOf(false)
                }


                // Mendapatkan tarikh hari ini.
                val today = Calendar.getInstance()

                // Mengosongkan masa supaya perbandingan
                // dibuat berdasarkan tarikh sahaja.
                today.set(Calendar.HOUR_OF_DAY, 0)
                today.set(Calendar.MINUTE, 0)
                today.set(Calendar.SECOND, 0)
                today.set(Calendar.MILLISECOND, 0)

                // Menukar tarikh hari ini kepada UTC
                // untuk digunakan oleh Material DatePicker.
                val todayUtc = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC")
                ).apply {
                    clear()
                    set(
                        today.get(Calendar.YEAR),
                        today.get(Calendar.MONTH),
                        today.get(Calendar.DAY_OF_MONTH)
                    )
                }.timeInMillis

                // Menyediakan DatePicker yang hanya membenarkan
                // tarikh hari ini dan tarikh akan datang.
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = todayUtc,

                    selectableDates = object : SelectableDates {

                        // Hanya benarkan hari ini sampai 6 hari akan datang
                        // (7 hari, sama macam Planner).
                        override fun isSelectableDate(
                            utcTimeMillis: Long
                        ): Boolean {
                            val sixDays = 6L * 24 * 60 * 60 * 1000
                            return utcTimeMillis in todayUtc..(todayUtc + sixDays)
                        }

                        // Benarkan tahun semasa dan tahun akan datang.
                        override fun isSelectableYear(
                            year: Int
                        ): Boolean {
                            return year >= today.get(Calendar.YEAR)
                        }
                    }
                )


                // Button untuk memilih tarikh Meal Planner.
                OutlinedButton(
                    onClick = {
                        showDatePicker = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    //icon date
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Choose Date"
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Choose Planner Date")
                }

                // Memaparkan Date Picker apabila pengguna memilih tarikh.
                if (showDatePicker) {
                    DatePickerDialog(
                        // Menutup Date Picker apabila pengguna bila pengguna batalkannya
                        onDismissRequest = {
                            showDatePicker = false
                        },

                        //button confirm untuk sahkan tarikh yang dipilih
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    // Mendapatkan tarikh yang dipilih
                                    val selectedMillis =
                                        datePickerState.selectedDateMillis

                                    // Memeriksa sama ada pengguna dah memilih tarikh.
                                    if (selectedMillis != null) {

                                        // Menukar tarikh kepada format yyyy-MM-dd.
                                        val formatter = SimpleDateFormat(
                                            "yyyy-MM-dd",
                                            Locale.getDefault()
                                        )

                                        // Memastikan tarikh yang dipilih tepat.
                                        formatter.timeZone =
                                            TimeZone.getTimeZone("UTC")

                                        // Tarikh baharu disimpan dalam selectedPlannerDate.
                                        selectedPlannerDate =
                                            formatter.format(Date(selectedMillis))
                                    }

                                    // Menutup Date Picker.
                                    showDatePicker = false
                                }
                            ) {
                                Text("Confirm")
                            }
                        },

                        //button cancel untuk pengguna batalkan
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showDatePicker = false
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        // Memaparkan kalendar untuk pemilihan tarikh.
                        DatePicker(
                            state = datePickerState
                        )
                    }
                }

                // Memaparkan tarikh yang telah dipilih.
                Text(
                    text = "Selected Date: $selectedPlannerDate",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Memeriksa sama ada resipi telah dimasukkan ke dalam Planner untuk tarikh yang dipilih.
                val isPlanned = viewModel.getMealsForDate(selectedPlannerDate)
                    .any {
                        it.recipe.title == recipe.title
                    }

                // Button untuk menambahkan resipi ke dalam Meal Planner.
                OutlinedButton(
                    onClick = {

                        // Memeriksa sama ada pengguna sudah login.
                        if (viewModel.isLoggedIn) {

                            // Jika sudah login, barulah boleh tambah resipi ke Planner.
                            viewModel.addToPlanner(recipe, selectedPlannerDate)

                        } else {

                            // Jika belum login, paparkan mesej Login Required.
                            showLoginRequiredDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    // Button takleh tekan kalau resipi dah ada dalam Meal Planner
                    enabled = !isPlanned,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (isPlanned) "Already Added to Planner"
                        else "Add to Planner"
                    )
                }


                // Membolehkan pengguna membuka Saved Recipes screen
                TextButton(
                    onClick = onSavedClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View My Saved Recipes")
                }
            }

        } else {

            // Memaparkan mesej jika tiada resipi dipilih.
            Text(
                text = "No recipe selected.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

    // Memaparkan AlertDialog Edit apabila admin tekan Edit Recipe.
    if (showEditDialog && recipe != null) {
        RecipeFormDialog(
            recipe = recipe,
            onDismiss = {
                showEditDialog = false
            },
            onSave = { updatedRecipe ->
                // Simpan perubahan dalam ViewModel.
                viewModel.updateRecipe(updatedRecipe)
                showEditDialog = false
            }
        )
    }

    // Memaparkan mesej apabila pengguna cuba Save Recipe atau Add to Planner tanpa login.
    if (showLoginRequiredDialog) {

        AlertDialog(
            // Menutup dialog apabila pengguna tekan luar dialog.
            onDismissRequest = {
                showLoginRequiredDialog = false
            },

            // Tajuk dialog.
            title = {
                Text("Login Required")
            },

            // Mesej meminta pengguna login dahulu.
            text = {
                Text(
                    "Please login first to save recipes or add meals to your planner."
                )
            },

            // Button OK untuk menutup dialog.
            confirmButton = {
                TextButton(
                    onClick = {
                        showLoginRequiredDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

// =====================================================
// RECIPE FORM DIALOG (ADMIN: ADD & EDIT)
// =====================================================

// AlertDialog untuk admin menambah resipi baharu atau mengedit resipi.
// recipe = null  -> borang kosong untuk Add Recipe.
// recipe != null -> borang diisi dengan data resipi untuk Edit Recipe.
@Composable
fun RecipeFormDialog(
    recipe: Recipe?,
    onDismiss: () -> Unit,
    onSave: (Recipe) -> Unit
) {

    // Setiap field diisi dengan data resipi semasa (atau kosong jika Add).
    var title by remember { mutableStateOf(recipe?.title ?: "") }
    var description by remember { mutableStateOf(recipe?.description ?: "") }
    var duration by remember { mutableStateOf(recipe?.duration ?: "") }
    var rating by remember { mutableStateOf(recipe?.rating ?: "") }
    var calories by remember { mutableStateOf(recipe?.calories?.toString() ?: "") }

    // Ingredients dan instructions dipisahkan menggunakan koma
    // (sama macam borang community post).
    var ingredientsText by remember {
        mutableStateOf(recipe?.ingredients?.joinToString(", ") ?: "")
    }
    var instructionsText by remember {
        mutableStateOf(recipe?.instructions?.joinToString(", ") ?: "")
    }

    // Menyimpan gambar yang dipilih daripada galeri.
    var selectedImageUri by remember { mutableStateOf(recipe?.imageUri) }

    // Membuka galeri telefon untuk memilih gambar.
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        // Kekalkan gambar lama jika pengguna batal pilih gambar.
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),

        title = {
            Text(if (recipe == null) "Add Recipe" else "Edit Recipe")
        },

        text = {

            // Borang boleh di-scroll jika terlalu panjang.
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // Button untuk memilih gambar makanan daripada galeri.
                OutlinedButton(
                    onClick = {
                        imagePicker.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ImageIcon,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Choose Food Image")
                }

                // Preview gambar yang dipilih.
                if (selectedImageUri != null) {
                    GalleryImage(
                        uri = selectedImageUri,
                        contentDescription = "Selected Food Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                // Input nama resipi.
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Recipe Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input penerangan resipi.
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input masa memasak.
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Cooking Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input rating resipi.
                OutlinedTextField(
                    value = rating,
                    onValueChange = { rating = it },
                    label = { Text("Rating") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input kalori (nombor sahaja).
                OutlinedTextField(
                    value = calories,
                    onValueChange = {
                        // Hanya nombor dibenarkan.
                        if (it.all { char -> char.isDigit() }) {
                            calories = it
                        }
                    },
                    label = { Text("Calories (kcal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input bahan: setiap bahan dipisahkan dengan koma.
                OutlinedTextField(
                    value = ingredientsText,
                    onValueChange = { ingredientsText = it },
                    label = { Text("Ingredients (separate with commas)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Input langkah: setiap langkah dipisahkan dengan koma.
                OutlinedTextField(
                    value = instructionsText,
                    onValueChange = { instructionsText = it },
                    label = { Text("Instructions (separate with commas)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        // Button Save menghantar resipi baharu / resipi yang telah diedit.
        confirmButton = {
            Button(
                onClick = {
                    val savedRecipe = Recipe(
                        // Add: id 0 (ViewModel akan beri id baharu).
                        // Edit: kekalkan id asal.
                        id = recipe?.id ?: 0,
                        title = title.trim(),
                        imageUri = selectedImageUri,
                        duration = duration.trim(),
                        rating = rating.trim(),
                        description = description.trim(),
                        calories = calories.toIntOrNull() ?: 0,
                        ingredients = ingredientsText
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() },
                        instructions = instructionsText
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    )

                    onSave(savedRecipe)
                },

                // Button hanya aktif jika semua field diisi dan gambar dipilih.
                enabled = title.isNotBlank() &&
                        description.isNotBlank() &&
                        duration.isNotBlank() &&
                        rating.isNotBlank() &&
                        calories.isNotBlank() &&
                        ingredientsText.isNotBlank() &&
                        instructionsText.isNotBlank() &&
                        selectedImageUri != null
            ) {
                Text("Save")
            }
        },

        // Button Cancel menutup dialog tanpa simpan.
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}