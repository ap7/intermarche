package com.intermarche.moninter.ui.store

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.location.Location
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.intermarche.moninter.data.util.runSuspendCatching
import io.reactivex.Maybe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

interface LocationProvider {
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    fun observeLastLocation(): Maybe<Location>

    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    suspend fun getLastLocation(): Location?
}

class AndroidLocationProvider(
    private val client: FusedLocationProviderClient,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LocationProvider {

    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override fun observeLastLocation(): Maybe<Location> {
        return Maybe.create { emitter ->
            runCatching {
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

    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override suspend fun getLastLocation() =
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                client.lastLocation.await()
            }.getOrNull()
        }
}
