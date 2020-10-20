package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable

class RemoteConfigApi(private val refreshIntervalSec: Long, private val defaultValue: Map<String, String>) : RemoteConfigContract {


    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(defaultValue)
    }



    override fun fetchRemoteConfigData(onSuccess: (() -> Unit)?, onFailed: ((t: Throwable) -> Unit)?) {
        remoteConfig.fetchAndActivate().addOnSuccessListener {
           onSuccess?.invoke()
        }.addOnFailureListener {
            onFailed?.invoke(it)
        }
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
    }
}