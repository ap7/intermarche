package com.intermarche.moninter.domain.onboarding

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.onboarding.Highlights.*

class IsHighlightShownUseCase(
        private val onboardingRepository: OnboardingRepository,
        private val userSession: UserSession
) {


    fun canShowHighlight(key: Highlights, needUserConnected: Boolean = false): Boolean {
        val ff = when (key) {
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
    STICKERS_MANUAL,
    STICKERS_HIGHLIGHT_ONBOARDING;
}
