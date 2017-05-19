package com.intermarche.moninter.network

import android.content.Context
import com.intermarche.moninter.utils.networkInfo

data class NetworkInfo(val isConnected: Boolean)

interface NetworkInfoService {
    fun getNetworkInfo(): NetworkInfo
}

class AndroidNetworkInfoService(private val context: Context) : NetworkInfoService {
    override fun getNetworkInfo(): NetworkInfo = context.networkInfo
}