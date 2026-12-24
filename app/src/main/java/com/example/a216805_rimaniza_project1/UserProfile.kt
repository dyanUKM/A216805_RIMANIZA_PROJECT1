package com.example.a216805_rimaniza_project1

// Simpan maklumat user
data class UserProfile(
    val username: String,
    val name: String,
    val email: String,
    val password: String,
    val isAdmin: Boolean = false  //true untuk admin, false untuk user biasa.
)