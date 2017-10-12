package com.intermarche.moninter.data.featureflipping


interface FeatureFlipping {
    fun isFeatureActivated(featureName: String) : Boolean
    fun getFeatures() : List<Feature>
    fun updateFeature(feature: Feature)
}
