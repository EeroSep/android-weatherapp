package com.example.newweatherapp.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.newweatherapp.data.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Finds where the phone is and turns the coordinates into a place name.
 * The location permission must be granted before calling [currentLocation].
 */
class DeviceLocationProvider(context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)

    /**
     * The phone's current location, or null if it can't be found (e.g. location is turned off).
     * Throws SecurityException if the permission is missing.
     */
    @SuppressLint("MissingPermission") // the UI asks for the permission before calling this
    suspend fun currentLocation(): Location? {
        // Balanced = city-level accuracy from Wi-Fi/cell towers. Faster and uses less battery than GPS.
        val cancellation = CancellationTokenSource()
        val position = try {
            fusedClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
                .await()
                ?: fusedClient.lastLocation.await() // fall back to the last known position
        } finally {
            cancellation.cancel()
        }
        position ?: return null

        val address = reverseGeocode(position.latitude, position.longitude)
        return Location(
            name = address?.locality ?: address?.subAdminArea ?: address?.adminArea ?: "My location",
            region = address?.adminArea,
            country = address?.countryName,
            latitude = position.latitude,
            longitude = position.longitude
        )
    }

    /** Coordinates -> address, using the phone's own Geocoder. Null if it fails. */
    private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale.ENGLISH)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Android 13+: asynchronous version with a callback
                suspendCancellableCoroutine { continuation ->
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            continuation.resume(addresses.firstOrNull())
                        }
                        override fun onError(errorMessage: String?) {
                            continuation.resume(null)
                        }
                    })
                }
            } else {
                // Older Android: blocking call, so run it off the main thread
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }
            }
        } catch (e: java.io.IOException) {
            null // no network or geocoder service: coordinates still work, just no name
        }
    }
}

/** Waits for a Play services Task without blocking, like a suspend function. */
private suspend fun <T> Task<T>.await(): T? = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it) }
    addOnFailureListener { continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}
