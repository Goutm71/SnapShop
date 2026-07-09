package com.snapshop.app.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.snapshop.app.core.common.SearchConstants
import com.snapshop.app.core.model.SearchLocation
import com.snapshop.app.core.util.DispatcherProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class DefaultLocationProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationPermissionManager: LocationPermissionManager,
    private val dispatchers: DispatcherProvider,
) : LocationProvider {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    override suspend fun getSearchLocation(): SearchLocation = withContext(dispatchers.io) {
        if (!locationPermissionManager.hasLocationPermission()) {
            return@withContext SearchConstants.defaultLocation
        }

        val androidLocation = runCatching {
            getCurrentLocation()
        }.getOrNull()

        androidLocation?.toSearchLocation() ?: SearchConstants.defaultLocation
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation() =
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token,
        ).await()
            ?: fusedLocationClient.lastLocation.await()

    private suspend fun android.location.Location.toSearchLocation(): SearchLocation {
        val latitude = latitude.toString()
        val longitude = longitude.toString()
        val label = resolveLocationLabel(latitude, longitude)
            ?: "$latitude,$longitude"

        return SearchLocation(
            latitude = latitude,
            longitude = longitude,
            locationLabel = label,
        )
    }

    private suspend fun resolveLocationLabel(latitude: String, longitude: String): String? {
        if (!Geocoder.isPresent()) return null

        return runCatching {
            val lat = latitude.toDouble()
            val lng = longitude.toDouble()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    Geocoder(context, Locale.getDefault()).getFromLocation(
                        lat,
                        lng,
                        1,
                    ) { addresses ->
                        if (continuation.isActive) {
                            continuation.resume(addresses.firstOrNull()?.let(::formatAddress))
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(lat, lng, 1)
                    ?.firstOrNull()
                    ?.let(::formatAddress)
            }
        }.getOrNull()
    }

    private fun formatAddress(address: android.location.Address): String {
        val city = address.locality?.takeIf { it.isNotBlank() }
        val region = address.adminArea?.takeIf { it.isNotBlank() }
        val country = address.countryName?.takeIf { it.isNotBlank() }

        return listOfNotNull(city, region, country)
            .distinct()
            .joinToString(", ")
            .ifBlank { address.getAddressLine(0).orEmpty() }
    }
}
