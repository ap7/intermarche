package com.intermarche.moninter.data.network.remoteconfig

import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Completable
import io.reactivex.Observable

class RemoteConfigApi(private val refreshIntervalSec: Long, private val defaultValue: Int) : RemoteConfigContract {


    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().apply {
        setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                                       .setMinimumFetchIntervalInSeconds(refreshIntervalSec)
                                       .build())
        setDefaultsAsync(defaultValue)
    }

    override fun fetchRemoteConfigData(): Completable {
        return  Completable.fromCallable {
            val task =  remoteConfig.fetchAndActivate()
            Tasks.await(task)
        }
    }

    override fun getRemoteConfigString(remoteKey: String): Observable<String> {
        return Observable.fromCallable { remoteConfig.getString(remoteKey) }
    }
}
