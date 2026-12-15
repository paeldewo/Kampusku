package id.ac.ub.kampusku.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PlaceResult(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Pencarian tempat dan alamat memakai Nominatim (OpenStreetMap). Tanpa API key.
 *
 * Aturan pakai Nominatim: wajib User-Agent yang jelas, maksimal sekitar 1 permintaan per detik,
 * dan tidak boleh dipakai untuk autocomplete. Karena itu pencarian hanya jalan saat tombol cari
 * ditekan, dan alamat dicari setelah peta berhenti digeser (lihat LocationPickerDialog).
 */
object PlaceSearch {

    private const val BASE = "https://nominatim.openstreetmap.org"
    private const val USER_AGENT = "Kampusku/1.0 (aplikasi tugas kuliah Android)"

    /** Alamat dari sebuah titik. Null kalau gagal atau tidak ada data. */
    suspend fun reverse(latitude: Double, longitude: Double): String? = withContext(Dispatchers.IO) {
        try {
            val url = "$BASE/reverse?format=jsonv2&zoom=18&accept-language=id" +
                    "&lat=$latitude&lon=$longitude"
            JSONObject(get(url)).optString("display_name").ifBlank { null }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    /** Cari tempat berdasarkan nama. Hasil diutamakan yang dekat titik [nearLat], [nearLng]. */
    suspend fun search(
        query: String,
        nearLat: Double? = null,
        nearLng: Double? = null
    ): List<PlaceResult> = withContext(Dispatchers.IO) {
        try {
            val q = URLEncoder.encode(query.trim(), "UTF-8")
            var url = "$BASE/search?format=jsonv2&limit=6&accept-language=id&countrycodes=id&q=$q"
            if (nearLat != null && nearLng != null) {
                // viewbox = kiri,atas,kanan,bawah (lon,lat). Tanpa bounded, hanya sebagai prioritas.
                url += "&viewbox=${nearLng - 0.3},${nearLat + 0.3},${nearLng + 0.3},${nearLat - 0.3}"
            }
            val array = JSONArray(get(url))
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val display = item.optString("display_name")
                    val name = item.optString("name").ifBlank { display.substringBefore(",") }
                    add(
                        PlaceResult(
                            name = name,
                            address = display,
                            latitude = item.getString("lat").toDouble(),
                            longitude = item.getString("lon").toDouble()
                        )
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun get(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.setRequestProperty("User-Agent", USER_AGENT)
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}