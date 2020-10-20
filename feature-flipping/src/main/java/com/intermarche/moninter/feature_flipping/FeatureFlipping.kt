package com.intermarche.moninter.feature_flipping

interface FeatureFlipping {
    fun isFeatureActivated(featureId: String): Boolean
    fun updateFeature(featureId: String, isEnabled: Boolean)
}
