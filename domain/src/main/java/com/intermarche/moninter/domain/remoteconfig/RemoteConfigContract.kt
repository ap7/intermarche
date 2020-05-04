package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable

interface RemoteConfigContract {

    fun fetchRemoteConfigData(): Observable<Boolean>

    fun getRemoteConfigString(remoteKey: String): Observable<String>

}