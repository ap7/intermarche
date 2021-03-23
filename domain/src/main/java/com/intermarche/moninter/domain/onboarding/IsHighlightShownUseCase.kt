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
            HIGHLIGHT_SCAN_HOME,
            HIGHLIGHT_SCAN_DETAIL ->
                FeatureFlippingConfig.isHighlightScanEnabled()
            STICKERS_MANUAL,
            STICKERS_HIGHLIGHT_ONBOARDING -> true
        }

        val userConnectedCondition = !needUserConnected || userSession.isSignedIn()

        return ff && userConnectedCondition && !onboardingRepository.isAlreadyShown(key)
    }

    fun hasSeenHighlight(key: Highlights) {
        onboardingRepository.seen(key)
    }
}

enum class Highlights {
    HIGHLIGHT_SCAN_HOME,
    HIGHLIGHT_SCAN_DETAIL,
    STICKERS_MANUAL,
    STICKERS_HIGHLIGHT_ONBOARDING;
}
