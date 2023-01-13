package com.intermarche.moninter.domain.remoteconfig

import io.reactivex.Observable
import kotlinx.coroutines.flow.SharedFlow

interface RemoteConfigContract {
    val onFetchFinished: SharedFlow<Result<Boolean>>

    suspend fun fetchRemoteConfigDataBlocking()

    fun getRemoteConfigString(remoteKey: String): Observable<String>
    suspend fun getRemoteConfigStringSuspend(remoteKey: String): Result<String>

    suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean
}
