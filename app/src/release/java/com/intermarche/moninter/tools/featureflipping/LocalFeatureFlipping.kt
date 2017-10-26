package com.intermarche.moninter.tools.featureflipping

object LocalFeatureFlipping : FeatureFlipping {

    override fun updateFeature(feature: Feature) {}
    override fun isFeatureActivated(feature: FeatureEnum) = feature.isActivatedByDefault
}

