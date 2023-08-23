package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.location.LocationManagerCompat
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.utils.isPermissionGranted
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Maybe
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidLocationSource(
    private val context: Context,
    private val locationProvider: LocationProvider,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LocationSource {

    override fun isLocationEnabled(): Boolean {
        val isLocationFeatureSupported =
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION)
        return if (isLocationFeatureSupported) {
            val locationManager: LocationManager =
                context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            LocationManagerCompat.isLocationEnabled(locationManager)
        } else {
            false
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun getLastLocation(): Result<LatLon?> =
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                if (isLocationEnabled() &&
                    (
                        context.isPermissionGranted(permission.ACCESS_FINE_LOCATION) ||
                            context.isPermissionGranted(permission.ACCESS_COARSE_LOCATION)
                        )
                ) {
                    locationProvider.getLastLocation()?.let {
                        LatLon(it.latitude, it.longitude)
                    }
                } else {
                    null
                }
            }
        }

    override suspend fun getCurrentLocation(): Result<LatLon?> =
        runSuspendCatching {
            if (isLocationEnabled() &&
                (
                    context.isPermissionGranted(permission.ACCESS_FINE_LOCATION) ||
                        context.isPermissionGranted(permission.ACCESS_COARSE_LOCATION)
                    )
            ) {
                locationProvider.getCurrentLocation()?.let {
                    LatLon(it.latitude, it.longitude)
                }
            } else {
                null
            }
        }

    override fun observeCurrentLocation(): Maybe<LatLon> {
        return observeRawLocation().map { LatLon(it.latitude, it.longitude) }
    }

    @SuppressLint("MissingPermission")
    override fun observeRawLocation(): Maybe<Location> {
        return Single.fromCallable {
            context.isPermissionGranted(permission.ACCESS_FINE_LOCATION)
        }.onErrorReturnItem(false)
            .flatMapMaybe { granted ->
                when {
                    granted -> locationProvider.observeLastLocation()
                    else -> Maybe.empty()
                }
            }
    }
}
