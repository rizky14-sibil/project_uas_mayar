package com.example.nearme.data

import com.example.nearme.model.Tempat
import com.example.nearme.network.RetrofitClient
import com.example.nearme.util.hitungJarak
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TempatRepository {

    private var memoryCache: List<Tempat> = emptyList()

    /** Ambil tempat kuliner di sekitar (lat, lon) dari OpenStreetMap, urut dari terdekat. */
    suspend fun cariKuliner(lat: Double, lon: Double, radiusMeter: Int): List<Tempat> =
        withContext(Dispatchers.IO) {
            val saring = "[\"amenity\"~\"^(restaurant|cafe|fast_food|food_court)\$\"]"
            val query = "[out:json][timeout:15];(" +
                    "node$saring(around:$radiusMeter,$lat,$lon);" +
                    "way$saring(around:$radiusMeter,$lat,$lon);" +
                    ");out center;"

            var respons: com.example.nearme.network.OverpassResponse? = null
            var lastException: Exception? = null

            for (endpoint in RetrofitClient.endpoints) {
                try {
                    val res = RetrofitClient.api.cari(endpoint, query)
                    if (res != null && !res.elements.isNullOrEmpty()) {
                        respons = res
                        break
                    }
                    if (res != null) {
                        respons = res // jika respons kosong (mis. tidak ada kuliner di dekat lokasi), tetap gunakan respons tersebut
                        break
                    }
                } catch (e: Exception) {
                    lastException = e
                }
            }

            if (respons == null && lastException != null) {
                // Jika server sibuk/timeout tapi ada cache memori sebelumnya, tampilkan cache tersebut
                if (memoryCache.isNotEmpty()) {
                    return@withContext memoryCache
                }
                throw lastException
            }

            val hasil = (respons?.elements ?: emptyList())
                .mapNotNull { e ->
                    val tags = e.tags ?: return@mapNotNull null
                    val nama = tags["name"]?.trim().orEmpty()
                    if (nama.isEmpty()) return@mapNotNull null

                    val latTempat = e.lat ?: e.center?.lat ?: return@mapNotNull null
                    val lonTempat = e.lon ?: e.center?.lon ?: return@mapNotNull null
                    val idAsli = e.id ?: return@mapNotNull null

                    Tempat(
                        // node, way, & relation bisa punya nomor id yang sama, jadi non-node dibuat negatif
                        id = if (e.type != "node") -idAsli else idAsli,
                        nama = nama,
                        kategori = namaKategori(tags["amenity"]),
                        alamat = buatAlamat(tags),
                        latitude = latTempat,
                        longitude = lonTempat,
                        jarakMeter = hitungJarak(lat, lon, latTempat, lonTempat)
                    )
                }
                .sortedBy { it.jarakMeter }
                .take(100)

            if (hasil.isNotEmpty()) {
                memoryCache = hasil
            }
            hasil
        }

    private fun namaKategori(amenity: String?): String = when (amenity) {
        "restaurant" -> "Restoran"
        "cafe" -> "Kafe"
        "fast_food" -> "Cepat Saji"
        "food_court" -> "Food Court"
        else -> "Lainnya"
    }

    private fun buatAlamat(tags: Map<String, String>): String {
        tags["addr:full"]?.let { return it }
        val jalan = tags["addr:street"]
        val nomor = tags["addr:housenumber"]
        val kota = tags["addr:city"]
        val bagian = listOfNotNull(
            jalan?.let { if (nomor != null) "$it No. $nomor" else it },
            kota
        )
        return if (bagian.isEmpty()) "Alamat belum tersedia" else bagian.joinToString(", ")
    }
}
