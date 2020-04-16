package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable

interface RemoteConfigContract {

    fun changeFetchTimeOut(timeout: Long)

    fun fetchRemoteConfigData(): Observable<Unit>

    fun getRemoteConfigString(remoteKey: String): Observable<String>

}