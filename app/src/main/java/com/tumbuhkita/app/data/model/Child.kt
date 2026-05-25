package com.tumbuhkita.app.data.model

data class Child(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "Laki-laki", // "Laki-laki" atau "Perempuan"
    val photoBase64: String = ""
)