package com.intermarche.moninter.domain.featureflipping

import com.google.gson.annotations.SerializedName
import io.reactivex.Observable

interface FeatureFlippingRepository {

    fun fetchAppFeatures(): Observable<List<Feature>>

    fun getAllFeatures(): List<Feature>
}

data class AppFeatures(@SerializedName("features") val featureList: List<Feature>)

data class Feature(@SerializedName("id") val featureId: String,
                   @SerializedName("name") val featureName: String,
                   @SerializedName("isEnabled") val isEnabled: Boolean)