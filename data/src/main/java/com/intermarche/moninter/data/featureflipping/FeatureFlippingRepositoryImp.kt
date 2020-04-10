package com.intermarche.moninter.data.featureflipping

import android.annotation.SuppressLint
import com.google.gson.GsonBuilder
import com.intermarche.moninter.domain.featureflipping.AppFeatures
import com.intermarche.moninter.domain.featureflipping.Feature
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import timber.log.Timber

class FeatureFlippingRepositoryImp(private val remoteConfigContract: RemoteConfigContract) : FeatureFlippingRepository {
    companion object {
        const val FEATURE_FLIPPING_REMOTE_KEY = "FeatureFlipping"
    }

    var appFeatures: List<Feature> = emptyList()

    @SuppressLint("CheckResult")
    override fun fetchAppFeatures() {
        remoteConfigContract.getRemoteConfigString(FEATURE_FLIPPING_REMOTE_KEY)
                .map {
                    appFeatures = GsonBuilder().create().fromJson(it, AppFeatures::class.java).featureList
                    return@map appFeatures
                }.subscribe({
                                Timber.d("AppFeatures: $it")
                            },
                            {
                                Timber.e(it)
                            })
    }

    override fun getFeatureById(featureId: String): Feature? {
        return appFeatures.firstOrNull {
            it.featureId == featureId
        }
    }

    override fun getAllFeatures(): List<Feature> {
        return appFeatures
    }

}