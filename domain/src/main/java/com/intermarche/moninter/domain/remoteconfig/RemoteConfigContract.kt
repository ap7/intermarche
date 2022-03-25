package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Completable
import io.reactivex.Observable
import kotlinx.coroutines.flow.SharedFlow

interface RemoteConfigContract {
    val newDataAvailable: SharedFlow<Unit>

    fun fetchRemoteConfigData(): Completable

    fun getRemoteConfigString(remoteKey: String): Observable<String>

    suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean
}
