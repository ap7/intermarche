package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.R

/**
 * Enum which contains list of flippable features with their id in feature_flipping_menu
 */
enum class FeatureEnum(val featureId: Int, val isActivatedByDefault: Boolean = false) {
    SYNC_CART(R.id.feature_cart),
    MOCK_PRODUCT_AVAILABILITY(R.id.feature_mock_product_availability),
    ITM_CONNECT(R.id.feature_itm_connect, isActivatedByDefault = true),
    AT_DEBUGGER(R.id.feature_at_debugger);


    companion object {
        private val map = FeatureEnum.values().associateBy(FeatureEnum::featureId)
        fun fromFeatureId(type: Int) = map[type]
    }
}

