package com.intermarche.moninter.ui.store

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity.GRANULARITY_PERMISSION_LEVEL
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.intermarche.moninter.data.util.runSuspendCatching
import io.reactivex.Maybe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.rx2.rxMaybe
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val context: Context
) : LocationProvider {

    companion object {
        private const val MAX_LOCATION_UPDATE_DURATION = 10000L
    }

    private val googleApiAvailability by lazy { GoogleApiAvailability.getInstance() }
    private val fusedLocationProviderClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override fun observeLastLocation(): Maybe<Location> = rxMaybe {
        getLastLocation()
    }

    @ExperimentalCoroutinesApi
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override suspend fun getLastLocation() = withContext(backgroundDispatcher) {
        runSafePlayServiceOrNull {
            runSuspendCatching {
                client.lastLocation.await()
            }.getOrNull()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    override suspend fun getCurrentLocation(): Location? = withContext(backgroundDispatcher) {
        runSafePlayServiceOrNull {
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
                } else {
                    lastLocation
                }
            }.getOrNull()
        }
    }

    private suspend fun isPlayServicesLocationApiAvailable(): Boolean =
        withContext(backgroundDispatcher) {
            val serviceState = googleApiAvailability.isGooglePlayServicesAvailable(context)
            if (serviceState == ConnectionResult.SUCCESS) {
                runSuspendCatching {
                    googleApiAvailability.checkApiAvailability(fusedLocationProviderClient).await()
                }.isSuccess
            } else {
                false
            }
        }

    private suspend fun <T> runSafePlayServiceOrNull(block: suspend () -> T?): T? =
        if (isPlayServicesLocationApiAvailable()) {
            block.invoke()
        } else {
            null
        }
}
