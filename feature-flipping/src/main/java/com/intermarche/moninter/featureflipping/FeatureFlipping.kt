package com.intermarche.moninter.featureflipping

interface FeatureFlipping {
    fun isFeatureActivated(featureId: String): Boolean
    fun updateFeature(featureId: String, isEnabled: Boolean)
}
