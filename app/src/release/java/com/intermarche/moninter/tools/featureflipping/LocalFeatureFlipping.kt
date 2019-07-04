package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.tools.featureflipping.FeatureEnum.PRODUCT_DETAILS_V3

object LocalFeatureFlipping : FeatureFlipping {

    override fun updateFeature(feature: Feature) {}
    override fun isFeatureActivated(feature: FeatureEnum) = feature.isActivatedByDefault
    fun isProductDetailsV3():Boolean{
        return isFeatureActivated(PRODUCT_DETAILS_V3)
    }
}

