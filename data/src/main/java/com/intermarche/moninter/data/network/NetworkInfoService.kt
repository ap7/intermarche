package com.intermarche.moninter.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.view.inputmethod.InputMethodManager

data class NetworkInfo(val isConnected: Boolean)

interface NetworkInfoService {
    fun getNetworkInfo(): NetworkInfo
}

class AndroidNetworkInfoService(private val context: Context) : NetworkInfoService {
    override fun getNetworkInfo(): NetworkInfo = context.networkInfo
}

val Context.connectivityManager: ConnectivityManager
    get() = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

val Context.inputMethodManager: InputMethodManager
    get() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

val Context.networkInfo: NetworkInfo
    get() {
        val isConnected = connectivityManager.activeNetworkInfo?.run { isConnectedOrConnecting } ?: false
        return NetworkInfo(isConnected)
    }