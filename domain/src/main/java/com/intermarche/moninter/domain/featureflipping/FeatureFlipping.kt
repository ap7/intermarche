package com.intermarche.moninter.domain.featureflipping

interface FeatureFlipping {
    fun isFeatureActivated(featureId: String): Boolean
    fun updateFeature(featureId: String, isEnabled: Boolean)
}
