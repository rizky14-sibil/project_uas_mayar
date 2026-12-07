package com.example.nearme.model

// Semua parameter punya nilai default supaya aman dibaca ulang oleh Gson (favorit).
data class Tempat(
    val id: Long = 0L,
    val nama: String = "",
    val kategori: String = "",
    val alamat: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    var jarakMeter: Float = -1f   // -1 = belum diketahui
)
