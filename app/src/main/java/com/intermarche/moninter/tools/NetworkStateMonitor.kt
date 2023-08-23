package com.intermarche.moninter.tools

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlin.properties.Delegates

object NetworkStateMonitor :
    ConnectivityManager.NetworkCallback(), DefaultLifecycleObserver {
    private lateinit var connectivityManager: ConnectivityManager

    private val _onNetworkResumedFlow: MutableSharedFlow<Unit> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val onNetworkResumedFlow: SharedFlow<Unit> = _onNetworkResumedFlow

    var lastConnectionState by Delegates.notNull<Boolean>()

    fun init(appContext: Context) {
        connectivityManager =
            appContext.getSystemService(AppCompatActivity.CONNECTIVITY_SERVICE) as ConnectivityManager
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        lastConnectionState = connectivityManager.isNetworkAvailable()
    }

    override fun onAvailable(network: Network) {
        super.onAvailable(network)
        if (!lastConnectionState) {
            _onNetworkResumedFlow.tryEmit(Unit)
            lastConnectionState = true
        }
    }

    override fun onLost(network: Network) {
        super.onLost(network)
        lastConnectionState = false
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        val builder =
            NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        connectivityManager.registerNetworkCallback(builder.build(), this)
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        connectivityManager.unregisterNetworkCallback(this)
    }
}

fun ConnectivityManager.isNetworkAvailable(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val networkCapabilities = this.activeNetwork ?: return false
        val activeNetwork =
            this.getNetworkCapabilities(networkCapabilities)
        when {
            activeNetwork?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> true
            activeNetwork?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> true
            else -> false
        }
    } else {
        this.activeNetworkInfo?.isConnected ?: false
    }
}
