package com.novaweather.app.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.novaweather.app.domain.model.City
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationRepository(context: Context) {

    private val appContext = context.applicationContext

    private val locationClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    @Suppress("MissingPermission")
    suspend fun getCurrentCity(): City {

        if (!hasPermission()) {
            throw SecurityException("Location permission required")
        }

        val location = withTimeoutOrNull(20000L) {
            suspendCancellableCoroutine<android.location.Location?> {
                continuation ->

                val cancellation = CancellationTokenSource()

                continuation.invokeOnCancellation {
                    cancellation.cancel()
                }

                locationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellation.token
                ).addOnSuccessListener { result ->
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }.addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(error)
                    }
                }.addOnCanceledListener {
                    continuation.cancel()
                }
            }
        } ?: throw IllegalStateException("Location unavailable")

        val address = withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                Geocoder(appContext, Locale.ENGLISH)
                    .getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )?.firstOrNull()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }

        return City(
            id = -1L,
            name = address?.locality
                ?: address?.subAdminArea
                ?: "Current location",
            latitude = location.latitude,
            longitude = location.longitude,
            country = address?.countryName,
            region = address?.adminArea
        )
    }
}
