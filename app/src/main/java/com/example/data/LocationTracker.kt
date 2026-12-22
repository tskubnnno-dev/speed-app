package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object LocationTracker {

    fun isGpsEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<LocationState> =
        withContext(Dispatchers.IO) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val tokenSource = CancellationTokenSource()
                val location: Location? = suspendCancellableCoroutine { cont ->
                    cont.invokeOnCancellation { tokenSource.cancel() }
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            // Fall back to lastLocation if fresh fix fails (common indoors / emulator)
                            client.lastLocation
                                .addOnSuccessListener { last ->
                                    if (cont.isActive) cont.resume(last)
                                }
                                .addOnFailureListener {
                                    if (cont.isActive) cont.resume(null)
                                }
                        }
                }

                if (location == null) {
                    return@withContext Result.failure(
                        IllegalStateException("GPS дохио олдсонгүй. Байршлаа гараар сонгож баталгаажуулна уу.")
                    )
                }

                val address = resolveAddress(context, location.latitude, location.longitude)
                Result.success(
                    LocationState(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracyMeters = if (location.hasAccuracy()) location.accuracy else 20f,
                        addressMn = address,
                        isConfirmed = false,
                        isUsingGps = true,
                        isFetching = false,
                        lastUpdatedMillis = System.currentTimeMillis(),
                        statusMessageMn = "GPS байршил амжилттай авлаа"
                    )
                )
            } catch (e: SecurityException) {
                Result.failure(IllegalStateException("Байршлын зөвшөөрөл олгогдоогүй байна."))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    @Suppress("DEPRECATION")
    private fun resolveAddress(context: Context, lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale("mn", "MN"))
            val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Synchronous helper safely wrapped on Dispatchers.IO
                geocoder.getFromLocation(lat, lon, 1)
            } else {
                geocoder.getFromLocation(lat, lon, 1)
            }
            val first = results?.firstOrNull()
            if (first != null) {
                listOfNotNull(first.adminArea, first.subAdminArea, first.locality, first.thoroughfare, first.featureName)
                    .distinct()
                    .joinToString(", ")
                    .ifBlank { formatCoordLabel(lat, lon) }
            } else {
                findNearestPresetLabel(lat, lon)
            }
        } catch (_: Exception) {
            findNearestPresetLabel(lat, lon)
        }
    }

    private fun findNearestPresetLabel(lat: Double, lon: Double): String {
        val nearest = SpeedDemoData.mongoliaPresets.minByOrNull {
            haversineMeters(lat, lon, it.latitude, it.longitude)
        }
        return if (nearest != null && haversineMeters(lat, lon, nearest.latitude, nearest.longitude) < 25_000.0) {
            "${nearest.regionMn}, ${nearest.nameMn} орчим"
        } else {
            formatCoordLabel(lat, lon)
        }
    }

    private fun formatCoordLabel(lat: Double, lon: Double): String =
        String.format(Locale.US, "Монгол Улс (%.4f, %.4f)", lat, lon)

    fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
