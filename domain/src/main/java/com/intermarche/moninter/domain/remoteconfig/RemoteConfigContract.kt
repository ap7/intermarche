package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable

interface RemoteConfigContract {

fun fetchRemoteString(remoteKey: String) : Observable<String>

}