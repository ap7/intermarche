package com.intermarche.moninter.tools.featureflipping

import android.content.Context
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CUSTOMISATION_HOME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DOUBLE_PANIER
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FID_ORDER_DATE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.JACKPOT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.PRODUCT_DETAILS_V3
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.USUAL_PRODUCTS_UPADTE

object LocalFeatureFlipping : FeatureFlipping {
    fun init(application: Context){
        // for tests
    }
    override fun updateFeature(feature: Feature) {}
    override fun isFeatureActivated(feature: FeatureEnum) = feature.isActivatedByDefault
    fun isProductDetailsV3Enabled(): Boolean {
        return isFeatureActivated(PRODUCT_DETAILS_V3)
    }

    fun isCustomisationHomeEnabled(): Boolean {
        return isFeatureActivated(CUSTOMISATION_HOME)
    }

    fun isDoublePanierActivated(): Boolean {
        return isFeatureActivated(DOUBLE_PANIER)
    }

    fun isJackpotEnabled(): Boolean {
        return isFeatureActivated(JACKPOT)
    }

    fun isFidOrderDateEnabled(): Boolean {
        return isFeatureActivated(FID_ORDER_DATE)
    }
    fun isUsualProductsUpdateEnabled() = isFeatureActivated(USUAL_PRODUCTS_UPADTE)

}

