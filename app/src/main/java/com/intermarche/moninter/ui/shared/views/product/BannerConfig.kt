package com.intermarche.moninter.ui.shared.views.product

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

object BannerConfig {
    // POSTION with first index is 1 (to be the same as in the ticket)
    const val LUCKY_CART_BANNER_POSITION = 8
    const val LUCKY_CART_BANNER_SEARCH_POSITION = 6
    const val LUCKY_CART_BANNER_SHOP = 3
    const val DIPTYQUE_BANNER_POSITION = 6
    const val DIPTYQUE_BANNER_SEARCH_POSITION = 4
    const val LUCKY_CART_REPEAT_AFTER = 30
    const val DISPLAY_BANNER_POSITION = 4
    const val MARRONIERS_BANNER_POSITION = 4
    const val DISPLAY_BANNER_SEARCH_POSITION = 11

    const val SEARCH_PLACEMENT_ID_RELEASE = 24041609
    const val SEARCH_PLACEMENT_ID_DEBUG = 23807583
    const val FAMILY_PLACEMENT_ID_RELEASE = 24041608
    const val FAMILY_PLACEMENT_ID_DEBUG = 23807582
    const val DISPLAY_PLACEMENT_ID_DEBUG = 23956711
    const val DISPLAY_PLACEMENT_ID_RELEASE = 23738496

    const val HOME_PLACEMENT_V2_ID_DEBUG = 28351968
    const val HOME_PLACEMENT_V2_ID_RELEASE = 28776277

    const val HOME_PLACEMENT_ID_DEBUG = 23807581
    const val HOME_PLACEMENT_ID_RELEASE = 23369241

    const val MARRONNIERS_PLACEMENT_ID_DEBUG = 28714940
    const val MARRONNIERS_PLACEMENT_ID_RELEASE = 28903900

    const val DISPLAY_RATIO: Float = 1077.0F / 480.0F
    const val QUADRIPTIQUE_HOME_POSITION = 2

    fun getShopPlacementId() =
        resolvePlacementId(MARRONNIERS_PLACEMENT_ID_DEBUG, MARRONNIERS_PLACEMENT_ID_RELEASE)

    fun getHomePlacementId() =
        if (FeatureFlippingConfig.isQuadriptiqueV2Enabled()) {
            resolvePlacementId(HOME_PLACEMENT_V2_ID_DEBUG, HOME_PLACEMENT_V2_ID_RELEASE)
        } else {
            resolvePlacementId(HOME_PLACEMENT_ID_DEBUG, HOME_PLACEMENT_ID_RELEASE)
        }

    private fun resolvePlacementId(debugId: Int, releaseId: Int) =
        if (isRelease) {
            releaseId
        } else {
            debugId
        }
}

val isRelease: Boolean by lazy {
    BuildConfig.BUILD_TYPE.contains("release", ignoreCase = true)
}
