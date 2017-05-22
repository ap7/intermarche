package com.intermarche.moninter.ui.search

import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import io.reactivex.Single

class SearchViewModel(private val networkInfoService: NetworkInfoService) {

    fun observeNetworkInfo(): Single<NetworkInfo> {
        return Single.create<NetworkInfo> { emitter -> emitter.onSuccess(networkInfoService.getNetworkInfo()) }
    }
}