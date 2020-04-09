package com.intermarche.moninter.domain.featureflipping

import com.google.gson.annotations.SerializedName

interface FeatureFlippingRepository {

    fun fetchAppFeatures()

    fun getFeatureById(featureId: String): Feature?

    fun getAllFeatures(): List<Feature>
}

data class AppFeatures(@SerializedName("features") val featureList: List<Feature>)

data class Feature(@SerializedName("id") val featureId: String,
                   @SerializedName("name") val featureName: String,
                   @SerializedName("isEnabled") val isEnabled: Boolean)