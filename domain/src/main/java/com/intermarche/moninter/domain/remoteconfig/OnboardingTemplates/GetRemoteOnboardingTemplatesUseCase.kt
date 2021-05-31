package com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates.PageTemplate
import io.reactivex.Single

class GetRemoteOnboardingTemplatesUseCase(
        private val remoteOnboardingTemplatesRepo: RemoteOnboardingTemplatesRepo,
        private val userProfile: UserProfile
) {
    private fun fetchOnboardingTemplates() = remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()

    fun getAppOnboarding(currentAppCodeVersion: String, currentAppVersion : String, isBagManagementActive : Boolean) : Single<OnBoardingResultType> {
        return if (shouldShowInstallOnboarding() || shouldShowUpdateOnBoarding(currentAppCodeVersion)) {
            fetchOnboardingTemplates()
                    .flatMap { onBoardingTemplates ->
                        if (shouldShowInstallOnboarding()) {
                            if (onBoardingTemplates.getInstallTemplates().isNullOrEmpty()) {
                                Single.just(NoOnBoardingToShow)
                            } else {
                                setLastVersionCode(currentAppCodeVersion)
                                Single.just(OnBoardingResultType.ShowInstallOnBoarding(onBoardingTemplates.getInstallTemplates()))
                            }
                        } else if (shouldShowUpdateOnBoarding(currentAppCodeVersion)) {
                            if (onBoardingTemplates.getUpdateTemplates().isNullOrEmpty() || currentAppVersion != onBoardingTemplates.updateTemplates.targetVersion) {
                                Single.just(NoOnBoardingToShow)
                            } else {
                                setLastVersionCode(currentAppCodeVersion)
                                val redirection = checkOnboardingUpdateConditions(onBoardingTemplates.getUpdateTemplates(), isBagManagementActive)
                                Single.just(redirection)
                            }
                        } else Single.just(NoOnBoardingToShow)
                    }
        } else {
            Single.just(NoOnBoardingToShow)
        }
    }

    private fun shouldShowInstallOnboarding(): Boolean {
        return userProfile.shouldShowOnboarding()
    }

    private fun shouldShowUpdateOnBoarding(currentAppVersionCode: String): Boolean {
        val lastVersionCode = userProfile.getLastVersionCode()
        return (currentAppVersionCode != lastVersionCode) && !userProfile.shouldShowOnboarding()
    }

    private fun setLastVersionCode(currentAppVersionCode: String) {
        userProfile.saveLastVersionCode(currentAppVersionCode)
    }

    private fun checkOnboardingUpdateConditions(updateTemplates: List<PageTemplate>, isBagManagementActive: Boolean) : OnBoardingResultType {
        var list = updateTemplates
        list = checkBagManagementConditions(list, isBagManagementActive)
       return if (list.isNullOrEmpty()) {
            NoOnBoardingToShow
        } else {
            ShowUpdateOnBoarding(list)
        }
    }

    private fun checkBagManagementConditions(list: List<PageTemplate>, isBagManagementActive: Boolean): List<PageTemplate> {
        val filteredList = list.filterNot { it.id == OnboardingTemplates.BAG_MANAGEMENT_TEMPLATE_ID }
        list.firstOrNull { it.id == OnboardingTemplates.BAG_MANAGEMENT_TEMPLATE_ID }?.let {
            return if (isBagManagementActive) list else filteredList
        } ?: return list
    }

    sealed class OnBoardingResultType {
        object NoOnBoardingToShow : OnBoardingResultType()
        class ShowInstallOnBoarding(val templatesList : List<PageTemplate>) : OnBoardingResultType()
        class ShowUpdateOnBoarding(val templatesList : List<PageTemplate>) : OnBoardingResultType()
    }
}