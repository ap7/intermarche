package com.intermarche.moninter.data.featureflipping

import android.annotation.SuppressLint
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.i_annotation.FeaturesData
import com.intermarche.moninter.feature_flipping.FEATURE_FLIPPING_REMOTE_KEY
import com.intermarche.moninter.feature_flipping.FeatureFlippingRepository
import io.reactivex.Observable

class FeatureFlippingRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : FeatureFlippingRepository {

    var appFeatures: List<Feature> = emptyList()

    @SuppressLint("CheckResult")
    override fun fetchAppFeatures(): Observable<List<Feature>> {
        return remoteConfigContract.getRemoteConfigString(FEATURE_FLIPPING_REMOTE_KEY)
                .map {
                    appFeatures = GsonBuilder().create().fromJson(it, FeaturesData::class.java).features
                    return@map appFeatures
                }
    }

    override fun getAllFeatures(): List<Feature> {
        return appFeatures
    }

}