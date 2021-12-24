package com.intermarche.moninter.domain.remoteconfig.onboardingtemplates

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates.Companion.BAG_MANAGEMENT_TEMPLATE_ID
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates.Companion.STICKERS_TEMPLATE_ID
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates.PageTemplate
import com.intermarche.moninter.domain.remoteconfig.remotePilotPdv.GetRemotePilotPdvUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Observable
import io.reactivex.Single

class GetRemoteOnboardingTemplatesUseCase(
    private val remoteOnboardingTemplatesRepo: RemoteOnboardingTemplatesRepo,
    private val userProfile: UserProfile,
    private val remotePilotPdvRepo: RemotePilotPdvRepo,
    private val userLocalStoreRepository: UserLocalStoreRepository
) {
    private fun fetchOnboardingTemplates() =
        remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()

    fun getAppOnboarding(
        currentAppCodeVersion: String,
        currentAppVersion: String
    ): Single<OnBoardingResultType> {
        return fetchOnboardingTemplates()
            .flatMap { onBoardingTemplates ->
                if (shouldShowInstallOnboarding()) {
                    val installPages =
                        onBoardingTemplates.installTemplates.templates.filter { !it.isDelayedDisplay }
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
        currentAppVersionCode: String
    ): Single<List<PageTemplate>> {
        val lastVersionCode = userProfile.getLastVersionCode()
        val seenOnboardings: Set<String> = userProfile.getShownOnboardings()

        val updatePages: List<PageTemplate> = if (currentAppVersionCode != lastVersionCode) {
            setLastVersionCode(currentAppVersionCode)
            updateTemplates.filter { !it.isDelayedDisplay }
        } else {
            emptyList()
        }
        return Single.just(updatePages)
            .flatMap(::filterOnboardingUpdateCustomConditions)
            .flatMap { pages ->
                // If there is standard onboardingUpdate page, display them.
                if (pages.isNotEmpty()) {
                    Single.just(pages)
                } else {
                    filterOnboardingUpdateCustomConditions(
                        updateTemplates.filter {
                            it.isDelayedDisplay &&
                                it.id !in seenOnboardings &&
                                it.displayRules?.isFullFiled() == true
                        }
                    )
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
            BAG_MANAGEMENT_TEMPLATE_ID -> checkBagManagementConditions()
            STICKERS_TEMPLATE_ID -> checkStickersConditions()
            else -> {
                checkStoreCondition(updateTemplates.storeIdCondition)
            }
        }
    }

    fun checkStoreCondition(storeIdCondition: String?): Single<Boolean> {
        return if (storeIdCondition == null) {
            Single.just(true)
        } else {
            GetRemotePilotPdvUseCase.isPilotPdv(
                remotePilotPdvRepo, userLocalStoreRepository,
                storeIdCondition,
                true,
                pilotEnabledFF = true
            )
        }
    }

    private fun checkBagManagementConditions(): Single<Boolean> {
        return GetRemotePilotPdvUseCase.isPilotPdv(
            remotePilotPdvRepo, userLocalStoreRepository,
            RemotePilotPdvRepo.PilotPdvListType.PILOT_BAG_MANAGEMENT.key,
            FeatureFlippingConfig.isBagManagementEnabled(),
            FeatureFlippingConfig.isBagManagementPilotEnabled()
        )
    }

    private fun checkStickersConditions(): Single<Boolean> {
        return GetRemotePilotPdvUseCase.isPilotPdv(
            remotePilotPdvRepo, userLocalStoreRepository,
            RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key,
            FeatureFlippingConfig.isFullInvestiEnabled(),
            true
        )
    }

    sealed class OnBoardingResultType {
        object NoOnBoardingToShow : OnBoardingResultType()
        class ShowInstallOnBoarding(val templatesList: List<PageTemplate>) : OnBoardingResultType()
        class ShowUpdateOnBoarding(val templatesList: List<PageTemplate>) : OnBoardingResultType()
    }
}
