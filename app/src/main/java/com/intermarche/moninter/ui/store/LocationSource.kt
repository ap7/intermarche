package com.intermarche.moninter.ui.store

import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable

interface LocationSource {
    fun observeCurrentLocation(): Observable<Location>
}

class AndroidLocationSource(private val client: FusedLocationProviderClient,
                            private val locationRequest: LocationRequest) : LocationSource {

    private val locationRelay = PublishRelay.create<Location>()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationRelay.accept(locationResult.lastLocation)
        }
    }
    private val locationObservable = locationRelay
            .doOnSubscribe { client.requestLocationUpdates(locationRequest, locationCallback, null) }
            .doOnDispose { client.removeLocationUpdates(locationCallback) }
            .replay(1)
            .autoConnect()

    override fun observeCurrentLocation(): Observable<Location> {
        return locationObservable
    }
}
