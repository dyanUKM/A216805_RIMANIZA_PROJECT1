
package com.example.a216805_rimaniza_project1

import android.net.Uri

// Simpan semua maklumat community recipe
data class CommunityPost(
    val id: Int,
    val username: String,
    val title: String,
    val caption: String,
    val imageRes: Int,
    val calories: Int,
    val duration: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val imageUri: Uri? = null,
    val isFavourite: Boolean = false
)