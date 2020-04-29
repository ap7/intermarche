package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RemoteConfigApi(private val refreshIntervalSec: Long, private val isDebugVersion: Boolean) : RemoteConfigContract {


    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(if (isDebugVersion) DEBUG_DEFAULT_VALUES else RELEASE_DEFAULT_VALUES)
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