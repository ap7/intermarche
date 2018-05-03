package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.content.Context
import android.location.Location
import android.provider.Settings
import android.provider.Settings.SettingNotFoundException
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.utils.isPermissionGranted
import io.reactivex.Maybe
import timber.log.Timber


interface LocationSource {
    fun observeCurrentLocation(): Maybe<LatLon>
    fun observeRawLocation(): Maybe<Location>
    fun isLocationEnabled(): Boolean
}

class AndroidLocationSource(private val context: Context,
                            private val locationProvider: LocationProvider) : LocationSource {

    override fun isLocationEnabled(): Boolean {
        val locationMode: Int
        try {
            locationMode = Settings.Secure.getInt(context.contentResolver, Settings.Secure.LOCATION_MODE)
        } catch (e: SettingNotFoundException) {
            Timber.e(e)
            return false
        }
        return locationMode != Settings.Secure.LOCATION_MODE_OFF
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
