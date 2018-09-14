package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.content.Context
import android.location.Location
import android.provider.Settings.Secure
import android.provider.Settings.SettingNotFoundException
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.utils.isPermissionGranted
import io.reactivex.Maybe
import timber.log.Timber

class AndroidLocationSource(private val context: Context,
                            private val locationProvider: LocationProvider) : LocationSource {

    override fun isLocationEnabled(): Boolean {
        val locationMode: Int
        try {
            locationMode = Secure.getInt(context.contentResolver, Secure.LOCATION_MODE)
        } catch (e: SettingNotFoundException) {
            Timber.e(e)
            return false
        }
        return locationMode != Secure.LOCATION_MODE_OFF
    }

    override fun observeCurrentLocation(): Maybe<LatLon> {
        return observeRawLocation().map { LatLon(it.latitude, it.longitude) }
    }

    override fun observeRawLocation(): Maybe<Location> {
        return Maybe
                .create<Boolean> { emitter ->
                    try {
                        emitter.onSuccess(context.isPermissionGranted(permission.ACCESS_FINE_LOCATION))
                    } catch (e: Exception) {
                        emitter.onError(e)
                    }
                }
                .flatMap { granted ->
                    when {
                        granted -> locationProvider.observeLastLocation()
                        else -> Maybe.empty<Location>()
                    }
                }
    }
}