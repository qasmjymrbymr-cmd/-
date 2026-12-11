package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed interface LocationDetectionResult {
    data class Success(val latitude: Double, val longitude: Double) : LocationDetectionResult
    data object PermissionRequired : LocationDetectionResult
    data object LocationServicesDisabled : LocationDetectionResult
    data class Unavailable(val messageAr: String) : LocationDetectionResult
}

class LocationDetector(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarseGranted || fineGranted
    }

    fun isLocationServiceEnabled(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return runCatching {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentCoordinates(): LocationDetectionResult {
        if (!hasLocationPermission()) {
            return LocationDetectionResult.PermissionRequired
        }
        if (!isLocationServiceEnabled()) {
            return LocationDetectionResult.LocationServicesDisabled
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        // 1. Try fresh current location with timeout
        val freshLocation = withTimeoutOrNull(8000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                fusedClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cts.token
                ).addOnSuccessListener { loc ->
                    if (cont.isActive) cont.resume(loc)
                }.addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

        if (freshLocation != null) {
            return LocationDetectionResult.Success(freshLocation.latitude, freshLocation.longitude)
        }

        // 2. Fallback to FusedLocationProviderClient.lastLocation
        val lastKnown = withTimeoutOrNull(3000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                fusedClient.lastLocation
                    .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
        if (lastKnown != null) {
            return LocationDetectionResult.Success(lastKnown.latitude, lastKnown.longitude)
        }

        // 3. Fallback to Android LocationManager providers
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val systemLocation = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).firstNotNullOfOrNull { provider ->
            runCatching { manager?.getLastKnownLocation(provider) }.getOrNull()
        }

        return if (systemLocation != null) {
            LocationDetectionResult.Success(systemLocation.latitude, systemLocation.longitude)
        } else {
            LocationDetectionResult.Unavailable(
                "تعذر تحديد الإحداثيات الحالية. تأكد من تفعيل خدمة الموقع أو ابحث عن منطقتك يدوياً."
            )
        }
    }
}
