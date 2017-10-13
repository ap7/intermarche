package com.intermarche.moninter.tools.featureflipping


interface FeatureFlipping {
    fun isFeatureActivated(feature: FeatureEnum): Boolean
    fun updateFeature(feature: Feature)
}
