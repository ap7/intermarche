package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.R

/**
 * Enum which contains list of flippable features with their id in feature_flipping_menu
 */
enum class FeatureEnum(val featureId: Int) {
    SYNC_CART(R.id.feature_cart);

    companion object {
        private val map = FeatureEnum.values().associateBy(FeatureEnum::featureId)
        fun fromFeatureId(type: Int) = map[type]
    }
}

