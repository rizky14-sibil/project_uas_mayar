package com.example.nearme

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nearme.data.Prefs
import com.example.nearme.model.Tempat
import com.example.nearme.util.formatJarak

class DetailActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_ID = "id"
        private const val EXTRA_NAMA = "nama"
        private const val EXTRA_KATEGORI = "kategori"
        private const val EXTRA_ALAMAT = "alamat"
        private const val EXTRA_LAT = "lat"
        private const val EXTRA_LON = "lon"
        private const val EXTRA_JARAK = "jarak"

        fun buatIntent(context: Context, t: Tempat): Intent =
            Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_ID, t.id)
                putExtra(EXTRA_NAMA, t.nama)
                putExtra(EXTRA_KATEGORI, t.kategori)
                putExtra(EXTRA_ALAMAT, t.alamat)
                putExtra(EXTRA_LAT, t.latitude)
                putExtra(EXTRA_LON, t.longitude)
                putExtra(EXTRA_JARAK, t.jarakMeter)
            }
    }

    private lateinit var tempat: Tempat
    private lateinit var btnFavorit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        tempat = Tempat(
            id = intent.getLongExtra(EXTRA_ID, 0L),
            nama = intent.getStringExtra(EXTRA_NAMA).orEmpty(),
            kategori = intent.getStringExtra(EXTRA_KATEGORI).orEmpty(),
            alamat = intent.getStringExtra(EXTRA_ALAMAT).orEmpty(),
            latitude = intent.getDoubleExtra(EXTRA_LAT, 0.0),
            longitude = intent.getDoubleExtra(EXTRA_LON, 0.0),
            jarakMeter = intent.getFloatExtra(EXTRA_JARAK, -1f)
        )

        findViewById<TextView>(R.id.tvNamaDetail).text = tempat.nama
        findViewById<TextView>(R.id.tvKategoriDetail).text = tempat.kategori
        findViewById<TextView>(R.id.tvAlamatDetail).text = tempat.alamat
        findViewById<TextView>(R.id.tvJarakDetail).text = "Jarak: ${formatJarak(tempat.jarakMeter)}"
        findViewById<TextView>(R.id.tvKoordinat).text =
            "Koordinat: ${tempat.latitude}, ${tempat.longitude}"

        btnFavorit = findViewById(R.id.btnFavoritDetail)
        perbaruiTombolFavorit()
        btnFavorit.setOnClickListener {
            val jadiFavorit = Prefs.toggleFavorit(this, tempat)
            perbaruiTombolFavorit()
            Toast.makeText(
                this,
                if (jadiFavorit) "Disimpan ke favorit" else "Dihapus dari favorit",
                Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<Button>(R.id.btnMaps).setOnClickListener { bukaPeta() }
        findViewById<Button>(R.id.btnBagikan).setOnClickListener { bagikanTempat() }
        findViewById<Button>(R.id.btnKembali).setOnClickListener { finish() }
    }

    private fun perbaruiTombolFavorit() {
        btnFavorit.text =
            if (Prefs.isFavorit(this, tempat.id)) "★ Hapus dari favorit" else "☆ Simpan ke favorit"
    }

    private fun bukaPeta() {
        val geo = Uri.parse("geo:0,0?q=${tempat.latitude},${tempat.longitude}(${Uri.encode(tempat.nama)})")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, geo))
        } catch (e: ActivityNotFoundException) {
            val web = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${tempat.latitude},${tempat.longitude}"
            )
            try {
                startActivity(Intent(Intent.ACTION_VIEW, web))
            } catch (e2: ActivityNotFoundException) {
                Toast.makeText(this, "Tidak ada aplikasi peta atau browser", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bagikanTempat() {
        val pesan = """
            📍 Ayo mampir ke ${tempat.nama}!
            
            Kategori: ${tempat.kategori}
            Alamat: ${tempat.alamat}
            Jarak: ${formatJarak(tempat.jarakMeter)}
            
            Lihat lokasi di Google Maps:
            https://www.google.com/maps/search/?api=1&query=${tempat.latitude},${tempat.longitude}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, pesan)
        }
        startActivity(Intent.createChooser(intent, "Bagikan via"))
    }
}
