package com.intermarche.moninter.ui.store

import android.Manifest.permission
import android.content.Context
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.utils.isPermissionGranted
import io.reactivex.Maybe

interface LocationSource {
    fun observeCurrentLocation(): Maybe<LatLon>
}

class AndroidLocationSource(private val context: Context,
                            private val locationProvider: LocationProvider) : LocationSource {

    override fun observeCurrentLocation(): Maybe<LatLon> {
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
                        granted -> locationProvider.observeLastLocation().map { LatLon(it.latitude, it.longitude) }
                        else -> Maybe.empty<LatLon>()
                    }
                }
    }
}
