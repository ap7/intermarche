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
            ACCOUNT_CONSOMIEUX_NEW -> canShowRepeatingHighlights(ACCOUNT_CONSOMIEUX_NEW)
        }

        val userConnectedCondition = !needUserConnected || userSession.isSignedIn()

        return ff && userConnectedCondition && !onboardingRepository.isAlreadyShown(key)
    }

    fun hasSeenHighlight(key: Highlights) {
        onboardingRepository.seen(key)
    }

    fun hasSeenRepeatingHighlight(key: Highlights, force: Boolean = false) {
        val numberSeen = if (!force) onboardingRepository.getDisplayNumber(key) + 1 else key.maxNumberDisplay
        onboardingRepository.setDisplayNumber(key, numberSeen)
    }

    private fun canShowRepeatingHighlights(key: Highlights) = onboardingRepository.getDisplayNumber(key) < key.maxNumberDisplay
}

enum class Highlights(val maxNumberDisplay: Int = 1) {
    STICKERS_MANUAL,
    STICKERS_HIGHLIGHT_ONBOARDING,
    ACCOUNT_CONSOMIEUX_NEW(3);
}
