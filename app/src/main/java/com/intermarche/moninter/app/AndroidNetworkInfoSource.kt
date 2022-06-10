package com.intermarche.moninter.app

import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkRequest
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoSource
import com.intermarche.moninter.tools.isNetworkAvailable
import io.reactivex.ObservableEmitter

class AndroidNetworkInfoSource(private val connectivityManager: ConnectivityManager) :
    NetworkInfoSource {
    override fun subscribe(emitter: ObservableEmitter<NetworkInfo>) {
        val networkRequest = NetworkRequest.Builder().build()

        val callback = object : NetworkCallback() {
            override fun onAvailable(network: Network) = emitter.onNext(getNetworkInfo())
            override fun onLost(network: Network) = emitter.onNext(getNetworkInfo())
        }

        connectivityManager.registerNetworkCallback(networkRequest, callback)
        emitter.setCancellable { connectivityManager.unregisterNetworkCallback(callback) }
        emitter.onNext(getNetworkInfo())
    }

    private fun getNetworkInfo(): NetworkInfo {
        return NetworkInfo(connectivityManager.isNetworkAvailable())
    }
}
