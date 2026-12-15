package id.ac.ub.kampusku.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.util.Locale

private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

// Koordinat ditulis dengan titik desimal apa pun bahasa HP-nya
private fun coord(lat: Double, lng: Double) = String.format(Locale.US, "%.6f,%.6f", lat, lng)

/**
 * Coba buka lewat aplikasi Google Maps dulu; kalau tidak ada, pakai browser.
 */
private fun startMaps(context: Context, appUri: Uri, webUri: Uri) {
    val appIntent = Intent(Intent.ACTION_VIEW, appUri).apply { setPackage(GOOGLE_MAPS_PACKAGE) }
    try {
        context.startActivity(appIntent)
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka peta", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Spot yang punya koordinat dibuka tepat di titiknya (pin berlabel nama spot).
 * Spot lama tanpa koordinat tetap dicari lewat nama.
 * Tanpa API key dan tanpa izin GPS.
 */
fun openSpotInMaps(context: Context, namaSpot: String, latitude: Double?, longitude: Double?) {
    if (latitude == null || longitude == null) {
        openInGoogleMaps(context, namaSpot)
        return
    }
    val xy = coord(latitude, longitude)
    val label = Uri.encode(namaSpot)
    startMaps(
        context,
        appUri = Uri.parse("geo:$xy?q=$xy($label)"),
        webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$xy")
    )
}

/**
 * Pratinjau rute dari posisi pengguna ke titik spot. Google Maps yang menentukan titik awalnya,
 * jadi aplikasi ini tidak butuh izin lokasi untuk fitur ini.
 */
fun openRouteInMaps(context: Context, latitude: Double, longitude: Double) {
    val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${coord(latitude, longitude)}")
    val appIntent = Intent(Intent.ACTION_VIEW, uri).apply { setPackage(GOOGLE_MAPS_PACKAGE) }
    try {
        context.startActivity(appIntent)
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka peta", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Pencarian berdasarkan nama (dipakai untuk spot lama yang belum punya koordinat).
 */
fun openInGoogleMaps(context: Context, placeName: String) {
    val query = Uri.encode(placeName)
    startMaps(
        context,
        appUri = Uri.parse("geo:0,0?q=$query"),
        webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
    )
}

/**
 * Buka sebuah titik koordinat di Google Maps (dipakai layar Sensor).
 * [label] opsional, tampil sebagai nama pin.
 */
fun openLocationInGoogleMaps(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String? = null
) {
    val xy = coord(latitude, longitude)
    val geo = if (label.isNullOrBlank()) "geo:$xy?q=$xy" else "geo:$xy?q=$xy(${Uri.encode(label)})"
    startMaps(
        context,
        appUri = Uri.parse(geo),
        webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$xy")
    )
}