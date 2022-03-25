package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Completable
import io.reactivex.Observable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.rx2.rxCompletable
import kotlinx.coroutines.tasks.await

class RemoteConfigApi(
    private val refreshIntervalSec: Long,
    private val defaultValue: Int,
    private val backgroundDispatcher: CoroutineDispatcher
) : RemoteConfigContract {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                .build()
        )
        setDefaultsAsync(defaultValue)
    }

    private val _newDataAvailable = MutableSharedFlow<Unit>()
    override val newDataAvailable: SharedFlow<Unit> = _newDataAvailable

    private suspend fun fetchRemoteConfig() {
        remoteConfig.fetchAndActivate().await()
        _newDataAvailable.emit(Unit)
    }

    override fun fetchRemoteConfigData(): Completable {
        return rxCompletable(backgroundDispatcher) {
            fetchRemoteConfig()
        }
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
    }

    override suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean {
        return remoteConfig.getBoolean(remoteKey)
    }
}
