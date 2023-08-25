package com.intermarche.moninter.ui.shared.views.product

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch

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

    private const val SEARCH_PLACEMENT_ID_RELEASE = 24041609
    private const val SEARCH_PLACEMENT_ID_DEBUG = 23807583
    private const val FAMILY_PLACEMENT_ID_RELEASE = 24041608
    private const val FAMILY_PLACEMENT_ID_DEBUG = 23807582
    private const val DISPLAY_PLACEMENT_ID_DEBUG = 23956711
    private const val DISPLAY_PLACEMENT_ID_RELEASE = 23738496

    private const val HOME_PLACEMENT_V2_ID_DEBUG = 28351968
    private const val HOME_PLACEMENT_V2_ID_RELEASE = 28776277

    private const val MARRONNIERS_PLACEMENT_ID_DEBUG = 28714940
    private const val MARRONNIERS_PLACEMENT_ID_RELEASE = 28903900

    const val DISPLAY_RATIO: Float = 1077.0F / 480.0F
    const val QUADRIPTIQUE_HOME_POSITION = 2

    sealed class AdPlacement(
        val debugId: Int,
        val releaseId: Int,
        val checkShopCta: Boolean = false,
    )

    object SearchPlacement : AdPlacement(
        debugId = SEARCH_PLACEMENT_ID_DEBUG,
        releaseId = SEARCH_PLACEMENT_ID_RELEASE,
    )

    object FamilyPlacement : AdPlacement(
        debugId = FAMILY_PLACEMENT_ID_DEBUG,
        releaseId = FAMILY_PLACEMENT_ID_RELEASE,
    )

    object DisplayPlacement : AdPlacement(
        debugId = DISPLAY_PLACEMENT_ID_DEBUG,
        releaseId = DISPLAY_PLACEMENT_ID_RELEASE,
        checkShopCta = true,
    )

    object ShopPlacement :
        AdPlacement(
            debugId = MARRONNIERS_PLACEMENT_ID_DEBUG,
            releaseId = MARRONNIERS_PLACEMENT_ID_RELEASE,
        )

    object HomePlacement :
        AdPlacement(
            debugId = HOME_PLACEMENT_V2_ID_DEBUG,
            releaseId = HOME_PLACEMENT_V2_ID_RELEASE,
            checkShopCta = true,
        )

    class AdsPlacementProvider {
        private val isRelease: Boolean by lazy {
            BuildConfig.BUILD_TYPE.contains("release", ignoreCase = true)
        }
        private val isProdEnv: Boolean by lazy {
            LocalEnvironmentSwitch.selectedEnvironment() == EnvironmentEnum.PROD
        }

        private val isServerToServerEnabled: Boolean by lazy {
            FeatureFlippingConfig.isS2sRetailMediaEnabled()
        }

        fun resolvePlacementId(adPlacement: AdPlacement): Int =
            if (isServerToServerEnabled) {
                if (isProdEnv) {
                    adPlacement.releaseId
                } else {
                    adPlacement.debugId
                }
            } else {
                if (isRelease) {
                    adPlacement.releaseId
                } else {
                    adPlacement.debugId
                }
            }
    }
}
