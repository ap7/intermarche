package com.intermarche.moninter.domain.onboarding

import java.util.concurrent.atomic.AtomicBoolean

interface OnboardingRepository {
    val isAccountCompletionShown: AtomicBoolean

    fun isAlreadyShown(key: Highlights): Boolean
    fun getDisplayNumber(key: Highlights): Int

    fun seen(key: Highlights)
    fun setDisplayNumber(key: Highlights, numberSeen: Int)

    fun reset()
}
