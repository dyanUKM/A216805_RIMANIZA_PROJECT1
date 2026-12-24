package com.example.a216805_rimaniza_project1

import android.net.Uri

// Simpan semua maklumat setiap recipe
data class Recipe(
    val id: Int, // id unik digunakan supaya admin boleh edit/delete resipi yang betul walaupun tajuk resipi ditukar.
    val title: String,
    val imageUri: Uri?, // imageUri adalah gambar yang dipilih dari galeri
    val duration: String,
    val rating: String,
    val description: String,
    val calories: Int,
    val ingredients: List<String>,
    val instructions: List<String>
)
