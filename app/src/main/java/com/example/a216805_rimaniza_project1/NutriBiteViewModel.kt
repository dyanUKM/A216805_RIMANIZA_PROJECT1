package com.example.a216805_rimaniza_project1

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class NutriBiteViewModel : ViewModel() {

    // =====================================================
    // SECTION 1: RECIPES
    // =====================================================

    // Menyimpan senarai semua resipi NutriBite.
    // Senarai bermula kosong: semua resipi ditambah oleh admin.
    // mutableStateListOf supaya resipi boleh ditambah, diedit dan dibuang,
    // dan semua screen akan dikemas kini secara automatik.
    val recipes = mutableStateListOf<Recipe>()

    // Admin menambah resipi baharu.
    fun addRecipe(recipe: Recipe) {

        // Menghasilkan ID baharu untuk resipi.
        // maxOfOrNull mengembalikan null jika senarai kosong.
        // ?: 0 memberikan nilai 0 jika tiada ID dijumpai.
        val newId = (recipes.maxOfOrNull { it.id } ?: 0) + 1

        // Simpan resipi dengan ID baharu.
        recipes.add(recipe.copy(id = newId))
    }


    // =====================================================
    // SECTION 1B: HIGHLIGHTED MEAL (dipilih oleh admin)
    // =====================================================

    // Menyimpan id resipi yang admin pilih sebagai Highlighted Meal.
    // null bermaksud belum ada resipi yang dipilih.
    private val _highlightedRecipeId = mutableStateOf<Int?>(null)

    // Mendapatkan resipi Highlighted Meal daripada senarai recipes.
    // Guna id supaya bila admin edit resipi, highlight turut dikemas kini.
    val highlightedRecipe: Recipe?
        get() = recipes.find { it.id == _highlightedRecipeId.value }

    // Memeriksa sama ada resipi ini ialah Highlighted Meal.
    fun isHighlighted(recipe: Recipe): Boolean {
        return _highlightedRecipeId.value == recipe.id
    }

    // Admin memilih resipi sebagai Highlighted Meal.
    fun setHighlightedRecipe(recipe: Recipe) {
        _highlightedRecipeId.value = recipe.id
    }

    // Admin membuang Highlighted Meal.
    fun clearHighlightedRecipe() {
        _highlightedRecipeId.value = null
    }


    // =====================================================
    // SECTION 2: SAVED RECIPES
    // =====================================================

    // Menyimpan resipi yang sedang dipilih.
    // mutableStateOf membolehkan perubahan nilai dikesan oleh Compose.
    // Recipe? bermaksud nilai boleh mengandungi objek Recipe atau null.
    private val _selectedRecipe = mutableStateOf<Recipe?>(null)

    // Membolehkan screen lain membaca resipi yang telah dipilih.
    val selectedRecipe: Recipe?
        get() = _selectedRecipe.value

    // Menyimpan senarai resipi yang telah di-Favourite oleh user
    // mutableStateListOf membolehkan resipi ditambah atau dibuang
    val savedRecipes = mutableStateListOf<Recipe>()

    // Memilih resipi untuk dipaparkan dalam Recipe Details Screen.
    fun selectRecipe(recipe: Recipe) {
        // Menyimpan resipi yang dipilih ke dalam selectedRecipe.
        _selectedRecipe.value = recipe
    }

    // Menyimpan resipi ke dalam Saved Recipes.
    fun saveRecipe(recipe: Recipe) {
        // Check sama ada resipi belum berada dalam senarai kalau takda tambah resipi
        if (recipe !in savedRecipes) {
            savedRecipes.add(recipe)
        }
    }

    // Memeriksa sama ada resipi telah disimpan.
    fun isSaved(recipe: Recipe): Boolean {
        return recipe in savedRecipes
    }

    // Membuang resipi daripada Saved Recipes.
    fun removeRecipe(recipe: Recipe) {
        savedRecipes.remove(recipe)
    }


    // =====================================================
    // SECTION 2B: ADMIN - EDIT & DELETE RESIPI
    // =====================================================

    // Admin mengemas kini maklumat resipi.
    fun updateRecipe(updated: Recipe) {

        // Mencari kedudukan resipi berdasarkan id.
        val index = recipes.indexOfFirst { it.id == updated.id }

        // Gantikan resipi lama dengan resipi yang telah diedit.
        if (index != -1) {
            recipes[index] = updated
        }

        // Kemas kini resipi yang sedang dipaparkan dalam Recipe Details.
        if (_selectedRecipe.value?.id == updated.id) {
            _selectedRecipe.value = updated
        }

        // Kemas kini salinan resipi dalam Saved Recipes dan Planner
        // setiap user supaya data sentiasa sama.
        for (key in userSavedRecipes.keys.toList()) {
            userSavedRecipes[key] = userSavedRecipes[key].orEmpty().map {
                if (it.id == updated.id) updated else it
            }
        }

        for (key in userPlannedMeals.keys.toList()) {
            userPlannedMeals[key] = userPlannedMeals[key].orEmpty().map {
                if (it.recipe.id == updated.id) it.copy(recipe = updated) else it
            }
        }
    }

    // Admin membuang resipi.
    fun deleteRecipe(recipe: Recipe) {

        // Buang resipi daripada senarai utama.
        recipes.removeAll { it.id == recipe.id }

        // Buang juga daripada Saved Recipes dan Planner setiap user.
        for (key in userSavedRecipes.keys.toList()) {
            userSavedRecipes[key] = userSavedRecipes[key].orEmpty().filter {
                it.id != recipe.id
            }
        }

        for (key in userPlannedMeals.keys.toList()) {
            userPlannedMeals[key] = userPlannedMeals[key].orEmpty().filter {
                it.recipe.id != recipe.id
            }
        }

        // Kosongkan resipi yang dipilih jika resipi itu telah dibuang.
        if (_selectedRecipe.value?.id == recipe.id) {
            _selectedRecipe.value = null
        }

        // Buang Highlighted Meal jika resipi itu telah dibuang.
        if (_highlightedRecipeId.value == recipe.id) {
            _highlightedRecipeId.value = null
        }
    }


    // =====================================================
    // SECTION 3: MEAL PLANNER
    // =====================================================

    // Menyimpan semua resipi yang dirancang mengikut tarikh.
    val plannedMeals = mutableStateListOf<PlannedMeal>()

    // Menambah resipi pada tarikh tersebut
    fun addToPlanner(recipe: Recipe, date: String) {

        // Check sama ada resipi sudah ditambah pada tarikh tersebut.
        val alreadyExists = plannedMeals.any {
            it.recipe.title == recipe.title && it.date == date
        }

        // Menambah resipi kalau takda  dalam tarikh tersebut.
        if (!alreadyExists) {
            plannedMeals.add(
                PlannedMeal(
                    recipe = recipe,
                    date = date
                )
            )
        }
    }

    // Mendapatkan resipi untuk tarikh tersebut.
    fun getMealsForDate(date: String): List<PlannedMeal> {
        //filter senarai resipi berdasarkan tarikh pilihan.
        return plannedMeals.filter {
            it.date == date
        }
    }

    // Mengira jumlah kalori untuk satu hari sahaja.
    fun getTotalCaloriesForDate(date: String): Int {
        //sumOf untuk jumlahkan kalori semua resipi
        return getMealsForDate(date).sumOf {
            it.recipe.calories
        }
    }

    // Membuang resipi daripada tarikh tersebut.
    fun removeFromPlanner(recipe: Recipe, date: String) {
        plannedMeals.removeAll {
            it.recipe.title == recipe.title && it.date == date
        }
    }

    // =====================================================
    // SECTION 4: COMMUNITIES
    // =====================================================
    // Menyimpan ID community post yang dipilih daripada Favourite.
    private val _selectedCommunityPostId = mutableStateOf<Int?>(null)

    // Membolehkan Communities Screen mendapatkan ID post yang dipilih.
    val selectedCommunityPostId: Int?
        get() = _selectedCommunityPostId.value

    // Memilih community post berdasarkan ID.
    fun selectCommunityPost(postId: Int) {
        _selectedCommunityPostId.value = postId
    }

    // Mengosongkan ID selepas post berjaya dibuka.
    fun clearSelectedCommunityPost() {
        _selectedCommunityPostId.value = null
    }

    // Menyimpan senarai community posts.
    // Senarai bermula kosong: semua post ditambah oleh user.
    // mutableStateListOf membolehkan post baharu ditambah dan perubahan pada senarai dikesan oleh Compose.
    val communityPosts = mutableStateListOf<CommunityPost>()


    // Menambah post baharu daripada user
    fun addCommunityPost(post: CommunityPost) {

        // Dapatkan pengguna yang sedang login.
        val currentUser = profile ?: return

        // Menghasilkan ID baharu untuk post
        // maxOfOrNull mengembalikan null jika senarai kosong.
        // ?: 0 memberikan nilai 0 jika tiada ID dijumpai.
        // + 1 menghasilkan ID baharu.
        val newId = (communityPosts.maxOfOrNull {
            it.id
        } ?: 0) + 1

        // Simpan post dengan username pengguna.
        communityPosts.add(
            0,
            post.copy(
                id = newId,
                username = currentUser.username
            )
        )
    }


    // Menambah atau membuang community recipe daripada Favourite.
    fun toggleFavouritePost(postId: Int) {

        // Mencari kedudukan post berdasarkan ID
        // indexOfFirst mengembalikan -1 jika post tidak dijumpai.
        val index = communityPosts.indexOfFirst {
            it.id == postId
        }

        if (index != -1) {

            // Mendapatkan post yang dipilih.
            val post = communityPosts[index]

            // Mengubah status Favourite
            communityPosts[index] = post.copy(
                isFavourite = !post.isFavourite
            )
        }
    }


    // Mendapatkan semua community recipes yang telah difavourite.
    val favouriteCommunityPosts: List<CommunityPost>
        get() = communityPosts.filter {
            it.isFavourite
        }


    // =====================================================
    // SECTION 5: PROFILE & LOGIN
    // =====================================================

    // Akaun admin tetap. Admin tidak boleh sign up, hanya login.
    // Ini tetapan akses, bukan data apps.
    private val adminAccount = UserProfile(
        username = "admin",
        name = "Administrator",
        email = "admin@nutribite.com",
        password = "admin123",
        isAdmin = true
    )

    // Menyimpan semua akaun user yang didaftarkan melalui Sign Up.
    // Senarai bermula kosong: akaun ditambah oleh pengguna.
    val users = mutableStateListOf<UserProfile>()

    // Menyimpan maklumat pengguna selepas login.
    // Null bermaksud pengguna belum login.
    private val _profile = mutableStateOf<UserProfile?>(null)

    // Membolehkan screens lain mendapatkan maklumat profile.
    val profile: UserProfile?
        get() = _profile.value

    // Memeriksa status login pengguna.
    val isLoggedIn: Boolean
        get() = _profile.value != null

    // Memeriksa sama ada yang login ialah admin.
    val isAdmin: Boolean
        get() = _profile.value?.isAdmin == true

    // Simpanan data setiap pengguna berdasarkan username.
    // Key = username, Value = data pengguna tersebut.
    // Data kekal selagi apps tidak ditutup (ViewModel sahaja, tiada Room).
    private val userSavedRecipes = mutableMapOf<String, List<Recipe>>()
    private val userPlannedMeals = mutableMapOf<String, List<PlannedMeal>>()
    private val userFavouritePostIds = mutableMapOf<String, Set<Int>>()

    // Mendaftar akaun user baharu daripada Sign Up Screen.
    // Pulangkan null jika berjaya, atau mesej error jika gagal.
    fun signUpUser(
        username: String,
        name: String,
        email: String,
        password: String
    ): String? {

        val cleanUsername = username.trim()

        // Username tidak boleh sama dengan admin atau user lain.
        val usernameTaken =
            cleanUsername.equals(adminAccount.username, ignoreCase = true) ||
                    users.any { it.username.equals(cleanUsername, ignoreCase = true) }

        if (usernameTaken) {
            return "Username is already taken."
        }

        // Tambah akaun baharu sebagai user biasa (isAdmin = false).
        users.add(
            UserProfile(
                username = cleanUsername,
                name = name.trim(),
                email = email.trim(),
                password = password,
                isAdmin = false
            )
        )

        return null
    }

    // Login menggunakan username dan password sahaja.
    // Pulangkan null jika berjaya, atau mesej error jika gagal.
    fun loginUser(
        username: String,
        password: String
    ): String? {

        val cleanUsername = username.trim()

        // Jika username admin, guna akaun admin.
        // Jika tidak, cari akaun dalam senarai users.
        val loggedInUser = if (cleanUsername.equals(adminAccount.username, ignoreCase = true)) {
            adminAccount
        } else {
            users.find { it.username.equals(cleanUsername, ignoreCase = true) }
        }

        // Akaun tidak wujud.
        if (loggedInUser == null) {
            return "Account not found. Please sign up first."
        }

        // Password salah.
        if (loggedInUser.password != password) {
            return "Incorrect password."
        }

        // Simpan pengguna yang sedang login.
        _profile.value = loggedInUser

        val key = loggedInUser.username

        // Pulihkan Saved Recipes pengguna ini (kalau pernah ada).
        savedRecipes.clear()
        savedRecipes.addAll(userSavedRecipes[key] ?: emptyList())

        // Pulihkan Meal Planner pengguna ini.
        plannedMeals.clear()
        plannedMeals.addAll(userPlannedMeals[key] ?: emptyList())

        // Pulihkan Favourite Community Posts pengguna ini.
        val favouriteIds = userFavouritePostIds[key] ?: emptySet()
        for (index in communityPosts.indices) {
            val post = communityPosts[index]
            communityPosts[index] = post.copy(
                isFavourite = post.id in favouriteIds
            )
        }

        return null
    }

    // Logout pengguna. Data disimpan dulu, baru dikosongkan.
    fun logoutUser() {

        // Simpan data pengguna semasa sebelum logout.
        val username = _profile.value?.username
        if (username != null) {
            // toList() / toSet() buat salinan supaya tak terjejas bila clear().
            userSavedRecipes[username] = savedRecipes.toList()
            userPlannedMeals[username] = plannedMeals.toList()
            userFavouritePostIds[username] = communityPosts
                .filter { it.isFavourite }
                .map { it.id }
                .toSet()
        }

        // Mengosongkan maklumat pengguna.
        _profile.value = null

        // Kosongkan paparan (data masih ada dalam Map di atas).
        savedRecipes.clear()
        plannedMeals.clear()

        for (index in communityPosts.indices) {
            val post = communityPosts[index]
            communityPosts[index] = post.copy(isFavourite = false)
        }

        // Mengosongkan resipi dan community post yang dipilih.
        _selectedRecipe.value = null
        _selectedCommunityPostId.value = null
    }

}