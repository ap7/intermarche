package com.intermarche.moninter.domain.onboarding

interface OnboardingRepository {
    fun isAlreadyShown(key: Highlights): Boolean

    fun seen(key: Highlights)

    fun reset()
}
