package com.intermarche.moninter.ui.splash

import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.BagManagementManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates
import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.remoteconfig.remotePilotPdv.GetRemotePilotPdvUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AppVersionManager
import io.reactivex.Single

class SplashViewModel(
        private val appVersionManager: AppVersionManager,
        private val userLocalStoreRepository: UserLocalStoreRepository,
        private val userSession: UserSession,
        private val userProfile: UserProfile,
        private val remoteOnboardingTemplatesUseCase: GetRemoteOnboardingTemplatesUseCase,
        private val remotePilotPdvUseCase: GetRemotePilotPdvUseCase,
        private val bagManagementManager: BagManagementManager
) {


    var deepLink: Uri? = null
    var shortcut: String? = null

    val isFreshVisitor: Boolean
        get() = !userSession.isSignedIn() && !userLocalStoreRepository.hasLocalStore()

    fun observeAppVersionInfo(): Single<AppVersionInfos> = appVersionManager.observeAppVersionInfo()

    fun dontShowInstallOnBoardingNextTime() {
        userProfile.shouldShowOnboarding(false)
    }

    fun getUserCardNumber() = userProfile.getAccount()?.loyaltyCard?.cardNumber

    fun getAppOnboarding(): Single<OnBoardingResultType> = bagManagementManager.isBagManagementActive(remotePilotPdvUseCase.getPilotPdv())
            .flatMap { remoteOnboardingTemplatesUseCase.getAppOnboarding(BuildConfig.VERSION_CODE.toString(), BuildConfig.HEADER_VERSION, it) }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
}
