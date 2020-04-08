package com.intermarche.moninter.data.network.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.data.R
import com.intermarche.moninter.data.network.UnexpectedException
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RemoteConfigApi(val refreshIntervalSec: Long) : RemoteConfigContract {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(R.xml.remote_config_defaults)
    }

    override fun fetchRemoteString(remoteKey: String): Observable<String> {

        val publisher: PublishSubject<String> = PublishSubject.create()

        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                publisher.onNext(remoteConfig.getString(remoteKey))
            } else {
                publisher.onError(UnexpectedException("Could not reach remote configuration."))
            }
        }

        return publisher
    }
}