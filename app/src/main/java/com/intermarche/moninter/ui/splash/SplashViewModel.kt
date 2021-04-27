package com.intermarche.moninter.ui.splash

import android.net.Uri
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AppVersionManager
import io.reactivex.Single

class SplashViewModel(private val appVersionManager: AppVersionManager,
                      private val userLocalStoreRepository: UserLocalStoreRepository,
                      private val userSession: UserSession,
                      private val userProfile: UserProfile) {


    var deepLink: Uri? = null
    var shortcut: String? = null

    val isFreshVisitor: Boolean
        get() = !userSession.isSignedIn() && !userLocalStoreRepository.hasLocalStore()

    fun observeAppVersionInfo(): Single<AppVersionInfos> = appVersionManager.observeAppVersionInfo()

    fun shouldShowOnBoarding() = userProfile.shouldShowOnboarding()
    fun dontShowOnBoardingNextTime() {
        userProfile.shouldShowOnboarding(false)
        if (FeatureFlippingConfig.isOnboardingUpdateEnabled()) {
            userProfile.shouldShowUpdateOnboarding(false)
        }
    }

    fun shouldShowUpdateOnBoarding() = !userProfile.shouldShowOnboarding() && userProfile.shouldShowUpdateOnboarding() && FeatureFlippingConfig.isOnboardingUpdateEnabled()

    fun getUserCardNumber() = userProfile.getAccount()?.loyaltyCard?.cardNumber
}
