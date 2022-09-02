package com.intermarche.moninter.ui.store

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.location.Location
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity.GRANULARITY_PERMISSION_LEVEL
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.intermarche.moninter.data.util.runSuspendCatching
import io.reactivex.Maybe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

interface LocationProvider {
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    fun observeLastLocation(): Maybe<Location>

    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    suspend fun getLastLocation(): Location?

    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    suspend fun getCurrentLocation(): Location?
}

class AndroidLocationProvider(
    private val client: FusedLocationProviderClient,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LocationProvider {

    companion object {
        private const val MAX_LOCATION_UPDATE_DURATION = 10000L
    }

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

    @ExperimentalCoroutinesApi
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override suspend fun getLastLocation() =
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                client.lastLocation.await()
            }.getOrNull()
        }

    override suspend fun getCurrentLocation(): Location? = withContext(backgroundDispatcher) {
        runSuspendCatching {
            val lastLocation = client.lastLocation.await()
            if (lastLocation == null) {
                val cancellationTokenSource = CancellationTokenSource()
                client.getCurrentLocation(
                    CurrentLocationRequest.Builder().apply {
                        setGranularity(GRANULARITY_PERMISSION_LEVEL)
                        setDurationMillis(MAX_LOCATION_UPDATE_DURATION)
                        setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                    }.build(),
                    cancellationTokenSource.token
                ).await(cancellationTokenSource)
                lastLocation
            } else {
                lastLocation
            }
        }.getOrNull()
    }
}
