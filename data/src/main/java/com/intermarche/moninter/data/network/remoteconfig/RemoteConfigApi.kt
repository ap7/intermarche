package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RemoteConfigApi(private val refreshIntervalSec: Long, private val isDebugVersion: Boolean) : RemoteConfigContract {

    companion object {
        const val REMOTE_CONFIG_TIMEOUT: Long = 3 // 3 seconds
    }

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setFetchTimeoutInSeconds(REMOTE_CONFIG_TIMEOUT)
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(if (isDebugVersion) DEBUG_DEFAULT_VALUES else RELEASE_DEFAULT_VALUES)
    }

    override fun changeFetchTimeOut(timeout: Long) {
        remoteConfig.setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                                    .setFetchTimeoutInSeconds(timeout)
                                                    .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                                    .build())
    }

    override fun fetchRemoteConfigData(): Observable<Unit> {

        val publisher = PublishSubject.create<Unit>()

        remoteConfig.fetchAndActivate().addOnCompleteListener {
            publisher.onNext(Unit)
        }

        return publisher
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
    }
}