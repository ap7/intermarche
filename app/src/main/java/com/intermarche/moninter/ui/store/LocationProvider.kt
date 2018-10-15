package com.intermarche.moninter.ui.store

import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import io.reactivex.Maybe

interface LocationProvider {
    fun observeLastLocation(): Maybe<Location>
}

class AndroidLocationProvider(private val client: FusedLocationProviderClient) : LocationProvider {

    override fun observeLastLocation(): Maybe<Location> {
        return Maybe.create<Location> { emitter ->
            client.lastLocation
                    .addOnCompleteListener {
                        if (it.result != null) emitter.onSuccess(it.result!!)
                        else emitter.onComplete()
                    }
                    .addOnFailureListener { emitter.onError(it) }
        }
    }
}
