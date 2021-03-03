package com.intermarche.moninter.domain.onboarding

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.onboarding.Highlights.*
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class IsHighlightShownUseCase(
        private val onboardingRepository: OnboardingRepository,
        private val userSession: UserSession
) {


    fun canShowHighlight(key: Highlights, needUserConnected: Boolean = false): Boolean {
        val ff = when (key) {
            HIGHLIGHT_LIST,
            HIGHLIGHT_CUSTOM_LIST,
            HIGHLIGHT_PRODUCT_DETAILS,
            HIGHLIGHT_PRODUCT_ADDITIVES ->
                FeatureFlippingConfig.isFeatureDiscoverySmartConsoEnabled()
            HIGHLIGHT_SCAN_HOME,
            HIGHLIGHT_SCAN_DETAIL ->
                FeatureFlippingConfig.isHighlightScanEnabled()
            HIGHLIGHT_FEATURE_BOTTOM_BAR,
            HIGHLIGHT_FEATURE_ACCOUNT ->
                FeatureFlippingConfig.isHighlightFeatureScorePersoEnabled()
            HIGHLIGHT_FEATURE_DETAIL ->
                FeatureFlippingConfig.isFeatureDiscoverySmartConsoEnabled()
                        || FeatureFlippingConfig.isHighlightFeatureScorePersoEnabled()
            STICKERS_MANUAL,
            STICKERS_HIGHLIGHT_ONBOARDING -> true
            USABILLA_EVENT_UNAVAILABLE_SCROLL -> FeatureFlippingConfig.isScanExtendedUnavailableCtaEnabled()
        }

        val userConnectedCondition = !needUserConnected || userSession.isSignedIn()

        return ff && userConnectedCondition && !onboardingRepository.isAlreadyShown(key)
    }


    fun hasSeenHighlight(key: Highlights) {
        onboardingRepository.seen(key)
    }
}

enum class Highlights {
    HIGHLIGHT_LIST,
    HIGHLIGHT_CUSTOM_LIST,
    HIGHLIGHT_PRODUCT_DETAILS,
    HIGHLIGHT_PRODUCT_ADDITIVES,
    HIGHLIGHT_FEATURE_BOTTOM_BAR,
    HIGHLIGHT_FEATURE_ACCOUNT,
    HIGHLIGHT_FEATURE_DETAIL,
    USABILLA_EVENT_UNAVAILABLE_SCROLL,
    HIGHLIGHT_SCAN_HOME,
    HIGHLIGHT_SCAN_DETAIL,
    STICKERS_MANUAL,
    STICKERS_HIGHLIGHT_ONBOARDING;
}
