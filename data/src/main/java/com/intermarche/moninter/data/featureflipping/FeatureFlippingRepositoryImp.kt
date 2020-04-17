package com.intermarche.moninter.data.featureflipping

import android.annotation.SuppressLint
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.featureflipping.AppFeatures
import com.intermarche.moninter.domain.featureflipping.Feature
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import io.reactivex.Observable

class FeatureFlippingRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : FeatureFlippingRepository {
    companion object {
        const val FEATURE_FLIPPING_REMOTE_KEY = "FeatureFlipping"
    }

    var appFeatures: List<Feature> = emptyList()

    @SuppressLint("CheckResult")
    override fun fetchAppFeatures(): Observable<List<Feature>> {
        return remoteConfigContract.getRemoteConfigString(FEATURE_FLIPPING_REMOTE_KEY)
                .map {
                    appFeatures = GsonBuilder().create().fromJson(it, AppFeatures::class.java).featureList
                    return@map appFeatures
                }
    }

    override fun getAllFeatures(): List<Feature> {
        return appFeatures
    }

}