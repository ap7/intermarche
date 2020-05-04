package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable

class RemoteConfigApi(private val refreshIntervalSec: Long, private val isDebugVersion: Boolean) : RemoteConfigContract {


    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(if (isDebugVersion) DEBUG_DEFAULT_VALUES else RELEASE_DEFAULT_VALUES)
    }

    override fun fetchRemoteConfigData(): Observable<Boolean> {
        return Observable.create { emitter ->
            remoteConfig.fetchAndActivate().addOnCompleteListener {
                it.exception?.let { exception ->
                    emitter.onError(exception)
                } ?: emitter.onNext(it.isSuccessful)
            }
        }
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
    }
}