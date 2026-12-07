package com.example.nearme.util

import android.location.Location

fun hitungJarak(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
    val hasil = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, hasil)
    return hasil[0]
}

fun formatJarak(meter: Float): String = when {
    meter < 0 -> "-"
    meter < 1000 -> "${meter.toInt()} m"
    else -> String.format("%.1f km", meter / 1000)
}
