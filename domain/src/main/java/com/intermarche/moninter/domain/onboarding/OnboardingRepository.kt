package com.intermarche.moninter.domain.onboarding

interface OnboardingRepository {
    fun isAlreadyShown(key: Highlights): Boolean
    fun getDisplayNumber(key: Highlights): Int

    fun seen(key: Highlights)
    fun setDisplayNumber(key: Highlights, numberSeen: Int)

    fun reset()
}
