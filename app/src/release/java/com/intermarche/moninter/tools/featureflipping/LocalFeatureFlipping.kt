package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CUSTOMISATION_HOME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DOUBLE_PANIER
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.PRODUCT_DETAILS_V3

object LocalFeatureFlipping : FeatureFlipping {

    override fun updateFeature(feature: Feature) {}
    override fun isFeatureActivated(feature: FeatureEnum) = feature.isActivatedByDefault
    fun isProductDetailsV3Enabled():Boolean{
        return isFeatureActivated(PRODUCT_DETAILS_V3)
    }
    fun isCustomisationHomeEnabled():Boolean{
        return isFeatureActivated(CUSTOMISATION_HOME)
    }
    fun isDoublePanierActivated():Boolean{
        return isFeatureActivated(DOUBLE_PANIER)
    }

}

