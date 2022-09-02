package com.intermarche.moninter.domain.utils

import android.location.Location
import com.intermarche.moninter.domain.store.LatLon
import io.reactivex.Maybe

interface LocationSource {
    fun observeCurrentLocation(): Maybe<LatLon>
    fun observeRawLocation(): Maybe<Location>
    fun isLocationEnabled(): Boolean
    suspend fun getLastLocation(): Result<LatLon?>
    suspend fun getCurrentLocation(): Result<LatLon?>
}
