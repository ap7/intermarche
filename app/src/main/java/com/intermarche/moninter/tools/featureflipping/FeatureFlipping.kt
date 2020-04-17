package com.intermarche.moninter.tools.featureflipping

interface FeatureFlipping {
    fun isFeatureActivated(featureId: String): Boolean
    fun updateFeature(featureId: String, isEnabled: Boolean)
}
