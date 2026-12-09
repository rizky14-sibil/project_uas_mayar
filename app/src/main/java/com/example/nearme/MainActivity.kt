package com.example.nearme

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.nearme.data.Prefs
import com.example.nearme.ui.FavoritFragment
import com.example.nearme.ui.JelajahFragment
import com.example.nearme.ui.PengaturanFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    // Fragment dibuat sekali supaya hasil pencarian tidak hilang saat pindah tab
    private val jelajahFragment = JelajahFragment()
    private val favoritFragment = FavoritFragment()
    private val pengaturanFragment = PengaturanFragment()

    private val mintaIzinNotifikasi = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* tidak ada tindakan khusus; kalau ditolak notifikasi tidak muncul */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Terapkan tema yang tersimpan di Prefs
        AppCompatDelegate.setDefaultNightMode(Prefs.ambilTema(this))

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_jelajah -> tampilkan(jelajahFragment)
                R.id.menu_favorit -> tampilkan(favoritFragment)
                R.id.menu_pengaturan -> tampilkan(pengaturanFragment)
                else -> return@setOnItemSelectedListener false
            }
            true
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.menu_jelajah
        }

        // Kalau izin lokasi sudah pernah diberikan, langsung minta izin notifikasi.
        // Kalau belum, JelajahFragment yang memanggilnya setelah dialog lokasi selesai
        // (supaya dua dialog izin tidak muncul bersamaan).
        val lokasiSudahBoleh = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        if (lokasiSudahBoleh) mintaIzinNotifikasiJikaPerlu()

        siapkanFcm()
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun mintaIzinNotifikasiJikaPerlu() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            mintaIzinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun siapkanFcm() {
        try {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                Prefs.simpanToken(applicationContext, token)
            }
            FirebaseMessaging.getInstance().subscribeToTopic("kuliner")
        } catch (e: Exception) {
            // Firebase belum disiapkan (google-services.json belum ada) -> abaikan
        }
    }
}
