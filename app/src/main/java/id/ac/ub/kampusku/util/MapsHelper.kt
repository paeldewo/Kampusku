package id.ac.ub.kampusku.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Membuka pencarian lokasi di Google Maps.
 * Tanpa API key dan tanpa izin GPS.
 */
fun openInGoogleMaps(context: Context, placeName: String) {
    val query = Uri.encode(placeName)

    // Prioritas 1: langsung ke aplikasi Google Maps
    val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")).apply {
        setPackage("com.google.android.apps.maps")
    }

    try {
        context.startActivity(mapsIntent)
    } catch (e: ActivityNotFoundException) {
        // Cadangan: HP tidak punya Google Maps, buka lewat browser
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
        )
        try {
            context.startActivity(webIntent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka peta", Toast.LENGTH_SHORT).show()
        }
    }
}