package com.intermarche.moninter.ui.onboarding

import com.intermarche.moninter.domain.UserProfile


class OnboardingViewModel(private val userProfile: UserProfile) {

    fun updateShouldShowOnboardingNextTime(shouldShowNext: Boolean) = userProfile.shouldShowOnboarding(shouldShowNext)
}
