package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Completable
import io.reactivex.Observable
import kotlinx.coroutines.flow.SharedFlow

interface RemoteConfigContract {
    val newDataAvailable: SharedFlow<Unit>

    fun fetchRemoteConfigData(): Completable
    suspend fun fetchRemoteConfigDataBlocking(): Result<Boolean>

    fun getRemoteConfigString(remoteKey: String): Observable<String>

    suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean
}
