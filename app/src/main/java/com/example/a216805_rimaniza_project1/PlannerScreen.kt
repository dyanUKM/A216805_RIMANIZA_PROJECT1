package com.example.a216805_rimaniza_project1

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


// Data untuk menyimpan maklumat tarikh yang dipaparkan dalam Planner.
private data class PlannerDay(
    val dateKey: String,
    val dayName: String,
    val dayNumber: String,
    val label: String
)

// Composable utama untuk paparkan Meal Planner Screen.
@Composable
fun PlannerScreen(
    viewModel: NutriBiteViewModel,
    onRecipeClick: (Recipe) -> Unit
) {

    // Menghasilkan senarai tujuh hari bermula daripada hari ini.
    val plannerDays = remember {
        (0..6).map { offset ->

            // Mendapatkan tarikh semasa menggunakan Calendar.
            val calendar = Calendar.getInstance()

            // Menambah bilangan hari berdasarkan nilai offset.
            // 0 bermaksud hari ini dan 6 bermaksud enam hari seterusnya.
            calendar.add(Calendar.DAY_OF_YEAR, offset)

            // Menukar tarikh kepada format tahun-bulan-hari.
            val dateKey = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(calendar.time)

            // Mendapatkan nama hari dalam format ringkas (mon, tue)
            val dayName = SimpleDateFormat(
                "EEE",
                Locale.getDefault()
            ).format(calendar.time)

            // Mendapatkan nombor hari dalam format dua digit (01, 11)
            val dayNumber = SimpleDateFormat(
                "dd",
                Locale.getDefault()
            ).format(calendar.time)

            // Menentukan label berdasarkan kedudukan hari.
            // Hari pertama ialah Today dan hari kedua ialah Tomorrow.
            // Hari seterusnya menggunakan nama hari.
            val label = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> dayName
            }

            // Membina objek PlannerDay menggunakan maklumat tarikh.
            PlannerDay(
                dateKey = dateKey,
                dayName = dayName,
                dayNumber = dayNumber,
                label = label
            )
        }
    }

    // STATE MANAGEMENT:
    // Menyimpan tarikh yang sedang dipilih oleh pengguna.
    // Tarikh pertama dipilih secara automatik sebagai tarikh permulaan.
    var selectedDate by remember {
        mutableStateOf(plannerDays.first().dateKey)
    }

    // Mendapatkan senarai resipi daripada ViewModel untuk tarikh yang dipilih sahaja.
    val plannedRecipes = viewModel.getMealsForDate(selectedDate)

    // Mengira jumlah kalori bagi tarikh yang dipilih sahaja.
    val totalCalories = viewModel.getTotalCaloriesForDate(selectedDate)

    // Mendapatkan nama hari berdasarkan tarikh yang dipilih.
    val selectedDay = plannerDays.first {
        it.dateKey == selectedDate
    }

    // Menyusun keseluruhan kandungan Planner Screen secara menegak
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {

        // =====================================================
        // SECTION 1: HEADER
        // =====================================================

        // Memaparkan icon dan teks bersebelahan
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                // Ikon Calendar
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(11.dp)
                        .size(30.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            //paparkan teks secara menegak
            Column {
                Text(
                    text = "My Meal Planner",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Plan your healthy meals",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        // =====================================================
        // SECTION 2: DATE SELECTION
        // =====================================================

        // Memaparkan pilihan hari untuk Meal Planner.
        Text(
            text = "Select Your Day",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = "Choose a day to view your planned meals.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        //Paparkan tarikh bersebelahan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()), // pengguna boleh melihat semua hari
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            plannerDays.forEach { day ->

                Surface(
                    onClick = {
                        // Mengemas kini tarikh apabila pengguna memilih hari
                        selectedDate = day.dateKey
                    },
                    shape = RoundedCornerShape(15.dp),
                    color = if (selectedDate == day.dateKey) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = if (selectedDate == day.dateKey) {
                        null
                    } else {
                        androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                ) {

                    // Menyusun teks tarikh dan hari secara menegak
                    Column(
                        modifier = Modifier
                            .width(75.dp)
                            .padding(vertical = 13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        //teks hari
                        Text(
                            text = day.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedDate == day.dateKey) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Spacer(Modifier.height(5.dp))

                        //teks tarikh
                        Text(
                            text = day.dayNumber,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (selectedDate == day.dateKey) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // =====================================================
        // SECTION 3: DAILY SUMMARY
        // =====================================================

        // Memaparkan jumlah resipi dan kalori untuk satu hari sahaja.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            //paparkan elemen secara menegak
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {

                //text summary hari yang dipilih
                Text(
                    text = "${selectedDay.label}'s Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(Modifier.height(16.dp))

                //pastikan teks total planned recipi and kalori bersebelahan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.75f
                        )
                    ) {

                        //pastikan text total planned recipi menegak
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = "${plannedRecipes.size}", //size untuk jumlahkan total planned recipi
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "Planned Meals",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.75f
                        )
                    ) {

                        //pastikan text total kalori menegak
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = "$totalCalories",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "Total kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))

        // =====================================================
        // SECTION 4: PLANNED RECIPES
        // =====================================================

        // Memaparkan hari yang dipilih dan planned resipi
        Text(
            text = "${selectedDay.label}'s Meals", //hari
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = "Your recipes for the selected day.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        // Memeriksa sama ada terdapat resipi untuk hari yang dipilih.
        if (plannedRecipes.isEmpty()) {

            // Memaparkan mesej apabila Planner masih kosong.
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                //paparkan elemen secara menegak
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {

                        //icon calendar
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(18.dp)
                                .size(42.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "Your Planner is Empty",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        text = "Add recipes to start planning your meals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        } else {

            // Menggunakan LazyColumn untuk memaparkan semua planned recipes.
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {

                // Mengulangi setiap resipi dalam senarai Meal Planner.
                items(
                    items = plannedRecipes,
                    // Menggunakan gabungan tarikh dan tajuk sebagai key unik.
                    key = { "${it.date}_${it.recipe.title}" }
                ) { plannedMeal ->

                    // Mendapatkan maklumat Recipe daripada plannedMeal.
                    val recipe = plannedMeal.recipe

                    // Card digunakan untuk memaparkan setiap resipi.
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        //paparkan elemen secara bersebelahan (gambar,maklumat resipi)
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Memaparkan gambar makanan.
                            GalleryImage(
                                uri = recipe.imageUri,
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .size(105.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )

                            Spacer(Modifier.width(13.dp))

                            //paparkan teks secara menegak
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                // Memaparkan nama resipi.
                                Text(
                                    text = recipe.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Memaparkan tempoh memasak.
                                Text(
                                    text = recipe.duration,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Memaparkan kalori bagi resipi.
                                Text(
                                    text = "${recipe.calories} kcal",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                // Membuka Recipe Details screen apabila ditekan.
                                TextButton(
                                    onClick = {
                                        // Menghantar resipi yang dipilih kepada callback.
                                        onRecipeClick(recipe)
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = 0.dp,
                                        vertical = 0.dp
                                    )
                                ) {
                                    Text(
                                        text = "View Recipe",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            // Membolehkan pengguna membuang resipi daripada Planner.
                            IconButton(
                                onClick = {
                                    // Memanggil ViewModel untuk membuang resipi berdasarkan objek Recipe dan tarikh yang dipilih.
                                    viewModel.removeFromPlanner(
                                        recipe,
                                        selectedDate
                                    )
                                }
                            ) {
                                //icon delete
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}