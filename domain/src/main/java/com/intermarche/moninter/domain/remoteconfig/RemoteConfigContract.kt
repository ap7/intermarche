package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Completable
import io.reactivex.Observable

interface RemoteConfigContract {


    fun fetchRemoteConfigData():Completable

    fun getRemoteConfigString(remoteKey: String): Observable<String>

}