package com.intermarche.moninter.domain

import androidx.annotation.Keep
import io.reactivex.Observable
import io.reactivex.ObservableEmitter
import io.reactivex.ObservableOnSubscribe

@Keep
data class NetworkInfo(val isConnected: Boolean)

interface NetworkInfoSource : ObservableOnSubscribe<NetworkInfo>

class NetworkInfoStream(source: (ObservableEmitter<NetworkInfo>) -> Unit) {

    constructor(source: NetworkInfoSource) : this(source::subscribe)

    private val networkInfoObservable = Observable
        .create<NetworkInfo>(source)
        .distinctUntilChanged()
        .replay(1)
        .refCount()

    fun observeNetworkInfo(): Observable<NetworkInfo> = networkInfoObservable
}
