package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable
import io.reactivex.internal.operators.single.SingleDoOnSuccess

interface RemoteConfigContract {

    fun fetchRemoteConfigData(onSuccess: (() -> Unit)?, onFailed: ((t: Throwable) -> Unit)?)

    fun getRemoteConfigString(remoteKey: String): Observable<String>

}