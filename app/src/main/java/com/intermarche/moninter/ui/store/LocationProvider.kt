package com.intermarche.moninter.ui.store

import android.annotation.SuppressLint
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import io.reactivex.Maybe

interface LocationProvider {
    fun observeLastLocation(): Maybe<Location>
}

class AndroidLocationProvider(private val client: FusedLocationProviderClient) : LocationProvider {

    @SuppressLint("MissingPermission")
    override fun observeLastLocation(): Maybe<Location> {
        return Maybe.create { emitter ->
            kotlin.runCatching {
                client.lastLocation
                    .addOnCompleteListener {
                        if (it.result != null) emitter.onSuccess(it.result!!)
                        else emitter.onComplete()
                    }
                    .addOnFailureListener { emitter.onError(it) }
            }.onFailure {
                emitter.onError(it)
            }
        }
    }
}
