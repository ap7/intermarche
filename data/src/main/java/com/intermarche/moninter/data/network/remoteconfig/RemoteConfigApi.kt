package com.intermarche.moninter.data.network.remoteconfig

import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Observable
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withContext

class RemoteConfigApi(
    private val refreshIntervalSec: Long,
    private val defaultValue: Int,
    private val backgroundDispatcher: CoroutineDispatcher
) : RemoteConfigContract {

    companion object {
        const val fetchTimeOutInSec = 3L
    }

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                .build()
        )
        setDefaultsAsync(defaultValue)
    }

    private val _onFetchFinished = MutableSharedFlow<Result<Boolean>>()
    override val onFetchFinished: SharedFlow<Result<Boolean>> = _onFetchFinished

    override suspend fun fetchRemoteConfigDataBlocking() {
        return withContext(backgroundDispatcher) {
            _onFetchFinished.emit(
                runSuspendCatching {
                    Tasks.await(remoteConfig.fetchAndActivate(), fetchTimeOutInSec, TimeUnit.SECONDS)
                }
            )
        }
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    override suspend fun getRemoteConfigStringSuspend(remoteKey: String): Result<String> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                remoteConfig.getString(remoteKey)
            }
        }
    }

    override suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean {
        return remoteConfig.getBoolean(remoteKey)
    }
}
