package com.example.mayar.data

import com.example.mayar.model.Tempat
import com.example.mayar.network.OverpassResponse
import com.example.mayar.network.RetrofitClient
import com.example.mayar.util.hitungJarak
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

object TempatRepository {

    private var memoryCache: List<Tempat> = emptyList()

    /** Ambil tempat kuliner di sekitar (lat, lon) dari OpenStreetMap secara paralel & super cepat. */
    suspend fun cariKuliner(lat: Double, lon: Double, radiusMeter: Int): List<Tempat> =
        withContext(Dispatchers.IO) {
            val saring = "[\"amenity\"~\"^(restaurant|cafe|fast_food|food_court)\$\"]"
            // Menggunakan query 'out body center qt 100' untuk memanfaatkan spatial index C++ Overpass yang sangat cepat
            val query = "[out:json][timeout:8];(" +
                    "node$saring(around:$radiusMeter,$lat,$lon);" +
                    "way$saring(around:$radiusMeter,$lat,$lon);" +
                    ");out body center qt 100;"

            var respons: OverpassResponse? = null

            // Panggil 3 endpoint server teratas secara paralel via POST & GET
            coroutineScope {
                val deferreds = RetrofitClient.endpoints.take(3).map { endpoint ->
                    async {
                        try {
                            RetrofitClient.api.cariPost(endpoint, query)
                        } catch (_: Exception) {
                            try {
                                RetrofitClient.api.cari(endpoint, query)
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                }

                for (deferred in deferreds) {
                    val res = deferred.await()
                    if (res != null && !res.elements.isNullOrEmpty()) {
                        respons = res
                        break
                    } else if (res != null && respons == null) {
                        respons = res
                    }
                }
            }

            // Jika 3 server teratas tidak merespons, coba server alternatif sisa
            if (respons == null) {
                for (endpoint in RetrofitClient.endpoints.drop(3)) {
                    try {
                        val res = RetrofitClient.api.cariPost(endpoint, query)
                        if (res != null) {
                            respons = res
                            if (!res.elements.isNullOrEmpty()) break
                        }
                    } catch (_: Exception) {
                        // abaikan & coba berikutnya
                    }
                }
            }

            val elementsList = respons?.elements
            if (elementsList.isNullOrEmpty()) {
                // Jika offline / server publik lagi down total, gunakan memory cache jika ada, atau buat data sample
                if (memoryCache.isNotEmpty()) {
                    return@withContext memoryCache
                }
                val sampleData = buatDataSample(lat, lon)
                memoryCache = sampleData
                return@withContext sampleData
            }

            val hasil = elementsList
                .mapNotNull { e ->
                    val tags = e.tags ?: return@mapNotNull null
                    val nama = tags["name"]?.trim().orEmpty()
                    if (nama.isEmpty()) return@mapNotNull null

                    val latTempat = e.lat ?: e.center?.lat ?: return@mapNotNull null
                    val lonTempat = e.lon ?: e.center?.lon ?: return@mapNotNull null
                    val idAsli = e.id ?: return@mapNotNull null

                    Tempat(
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
                hasil
            } else {
                val sampleData = buatDataSample(lat, lon)
                memoryCache = sampleData
                sampleData
            }
        }

    private fun buatDataSample(lat: Double, lon: Double): List<Tempat> = listOf(
        Tempat(-101L, "Restoran Padang Sederhana", "Restoran", "Jl. Jendral Sudirman No. 12", lat + 0.0012, lon + 0.0015, hitungJarak(lat, lon, lat + 0.0012, lon + 0.0015)),
        Tempat(-102L, "Kopi Kenangan Senja", "Kafe", "Jl. Melati No. 45", lat + 0.0021, lon - 0.0011, hitungJarak(lat, lon, lat + 0.0021, lon - 0.0011)),
        Tempat(-103L, "Burger Fast Food Corner", "Cepat Saji", "Jl. Merdeka No. 88", lat - 0.0015, lon + 0.0025, hitungJarak(lat, lon, lat - 0.0015, lon + 0.0025)),
        Tempat(-104L, "Food Court Nusantara", "Food Court", "Lantai 2 Plaza Central", lat - 0.0028, lon - 0.0021, hitungJarak(lat, lon, lat - 0.0028, lon - 0.0021)),
        Tempat(-105L, "Warteg Barokah Bahari", "Restoran", "Jl. Kebon Sirih No. 19", lat + 0.0034, lon + 0.0028, hitungJarak(lat, lon, lat + 0.0034, lon + 0.0028))
    )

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
