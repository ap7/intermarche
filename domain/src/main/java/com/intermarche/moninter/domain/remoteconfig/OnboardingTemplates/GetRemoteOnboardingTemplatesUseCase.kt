package com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.bagmanagement.BagManagementManager
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates.Companion.BAG_MANAGEMENT_TEMPLATE_ID
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates.PageTemplate
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.internal.operators.observable.ObservableWindow

class GetRemoteOnboardingTemplatesUseCase(
        private val remoteOnboardingTemplatesRepo: RemoteOnboardingTemplatesRepo,
        private val userProfile: UserProfile,
        private val bagManagementManager: BagManagementManager,
        private val remotePilotPdvRepo: RemotePilotPdvRepo
) {
    private fun fetchOnboardingTemplates() = remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()

    fun getAppOnboarding(currentAppCodeVersion: String, currentAppVersion : String) : Single<OnBoardingResultType> {
        return fetchOnboardingTemplates()
            .flatMap { onBoardingTemplates ->
                if (shouldShowInstallOnboarding()) {
                    val installPages = onBoardingTemplates.installTemplates.templates.filter { !it.isDelayedDisplay }
                    if (installPages.isNullOrEmpty()) {
                        Single.just(NoOnBoardingToShow)
                    } else {
                        setLastVersionCode(currentAppCodeVersion)
                        Single.just(OnBoardingResultType.ShowInstallOnBoarding(installPages))
                    }

                } else if (currentAppVersion != onBoardingTemplates.updateTemplates.targetVersion) {
                    Single.just(NoOnBoardingToShow)

                } else { // Check for onboarding updates
                    filterOnboardingTemplatesToShow(
                        onBoardingTemplates.updateTemplates.templates,
                        currentAppCodeVersion
                    ).map {
                        if (it.isEmpty()) {
                            NoOnBoardingToShow
                        } else {
                            ShowUpdateOnBoarding(it)
                        }
                    }
                }
            }.onErrorReturn { NoOnBoardingToShow }
    }

    private fun shouldShowInstallOnboarding(): Boolean {
        return userProfile.shouldShowOnboarding()
    }

    private fun filterOnboardingTemplatesToShow(
        updateTemplates: List<PageTemplate>,
        currentAppVersionCode: String): Single<List<PageTemplate>> {
        val lastVersionCode = userProfile.getLastVersionCode()
        val seenOnboardings: Set<String> = userProfile.getShownOnboardings()

        val updatePages: List<PageTemplate> = if (currentAppVersionCode != lastVersionCode) {
            setLastVersionCode(currentAppVersionCode)
            updateTemplates.filter { !it.isDelayedDisplay }

        } else { emptyList() }

        return Single.just(updatePages)
            .flatMap(::filterOnboardingUpdateCustomConditions)
            .flatMap { pages ->
                // If there is standard onboardingUpdate page, display them.
                if (pages.isNotEmpty()) {
                    Single.just(pages)
                } else {
                    filterOnboardingUpdateCustomConditions(updateTemplates.filter {
                        it.isDelayedDisplay
                        && it.id !in seenOnboardings
                        && it.displayRules?.isFullFiled() == true
                        })
                        .map {
                            if (it.isNotEmpty()) {
                                val pageToShow = it.first()
                                userProfile.saveShownOnboarding(pageToShow.id)
                                listOf(pageToShow)
                            } else it
                        }
                }
            }
    }

    private fun setLastVersionCode(currentAppVersionCode: String) {
        userProfile.saveLastVersionCode(currentAppVersionCode)
    }

    private fun filterOnboardingUpdateCustomConditions(pages: List<PageTemplate>): Single<List<PageTemplate>> {
        return Observable.fromIterable(pages)
            .flatMapSingle { page ->
                checkOnboardingUpdateCustomConditions(page)
                    .map { toShow -> page to toShow }
            }
            .toList()
            .map { pageToShow ->
                pageToShow.filter { it.second }.map { it.first }
            }
    }

    private fun checkOnboardingUpdateCustomConditions(updateTemplates: PageTemplate): Single<Boolean> {
        return when (updateTemplates.id) {
            BAG_MANAGEMENT_TEMPLATE_ID ->  checkBagManagementConditions()
            else -> Single.just(true)
        }
    }

    private fun checkBagManagementConditions(): Single<Boolean> {
        return remotePilotPdvRepo.getPilotPdvList().flatMap {
            bagManagementManager.isBagManagementActive(it)
        }
    }

    sealed class OnBoardingResultType {
        object NoOnBoardingToShow : OnBoardingResultType()
        class ShowInstallOnBoarding(val templatesList : List<PageTemplate>) : OnBoardingResultType()
        class ShowUpdateOnBoarding(val templatesList : List<PageTemplate>) : OnBoardingResultType()
    }
}