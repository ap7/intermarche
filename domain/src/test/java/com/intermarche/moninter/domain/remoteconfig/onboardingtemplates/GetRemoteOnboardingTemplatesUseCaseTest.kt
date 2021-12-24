package com.intermarche.moninter.domain.remoteconfig.onboardingtemplates

import android.content.SharedPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.Data.page1
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class GetRemoteOnboardingTemplatesUseCaseTest {

    @Mock
    lateinit var remoteOnboardingTemplatesRepo: RemoteOnboardingTemplatesRepo

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var remotePilotPdvRepo: RemotePilotPdvRepo

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: GetRemoteOnboardingTemplatesUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        useCase = GetRemoteOnboardingTemplatesUseCase(
            remoteOnboardingTemplatesRepo,
            userProfile,
            remotePilotPdvRepo,
            userLocalStoreRepository
        )
    }

    @Test
    fun should_get_onboardings_on_install() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates()
            )
        )
        given(userProfile.shouldShowOnboarding()).willReturn(true)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowInstallOnBoarding &&
                it.templatesList == listOf(Data.page1, Data.page2)
        }
        verify(userProfile).saveLastVersionCode("1234")
    }

    @Test
    fun should_get_update_onboardings_on_update() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates()
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(Data.page3, Data.page4)
        }
        verify(userProfile).saveLastVersionCode("1234")
    }

    @Test
    fun sohuld_not_get_update_onboardings_on_wrong_version() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates()
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)

        // When
        val res = useCase.getAppOnboarding("1234", "7.3.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
        }
    }

    @Test
    fun should_get_delayed_onboarding_on_update() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(updatePages = listOf(Data.page5, Data.page6))
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(Data.page5)
        }

        verify(userProfile).saveLastVersionCode("1234")
    }

    @Test
    fun should_get_delayed_onboarding_after_update() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(updatePages = listOf(Data.page5, Data.page6))
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getLastVersionCode()).willReturn("1234")
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(Data.page5)
        }
    }

    @Test
    fun should_not_get_bagmanagement_onboarding_when_not_available() {
        // Given
        val page = Data.page1.copy(id = "consigne_sac")

        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(
                    updatePages = listOf(
                        page
                    )
                )
            )
        )
        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        given(remotePilotPdvRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_BAG_MANAGEMENT.key)).willReturn(
            Single.just(listOf("12345"))
        )
        val store: Store = mock()
        given(store.id).willReturn("01234")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getBagManagementId()),
                any()
            )
        ).willReturn(true)
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getBagManagementPilotId()),
                any()
            )
        ).willReturn(true)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
        }
    }

    @Test
    fun should_get_bagmanagement_onboarding_when_available() {
        // Given
        val page = Data.page1.copy(id = "consigne_sac")
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(
                    updatePages = listOf(
                        page
                    )
                )
            )
        )
        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        given(remotePilotPdvRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_BAG_MANAGEMENT.key)).willReturn(
            Single.just(listOf("12345"))
        )
        val store: Store = mock()
        given(store.id).willReturn("12345")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getBagManagementId()),
                any()
            )
        ).willReturn(true)
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getBagManagementPilotId()),
                any()
            )
        ).willReturn(true)
        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        // res.assertValue(GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding(listOf(page)))
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(page)
        }
    }

    @Test
    fun should_not_get_stickers_onboarding_when_not_available() {
        // Given
        val page = Data.page1.copy(
            id = "op_vignette", isDelayedDisplay = true,
            displayRules = OnboardingTemplates.DisplayRuleDate(LocalDateTime.parse("2021-08-11T10:00:00"))
        )

        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(
                    updatePages = listOf(
                        page
                    )
                )
            )
        )
        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        given(remotePilotPdvRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(listOf("12345"))
        )
        val store: Store = mock()
        given(store.id).willReturn("01234")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any()
            )
        ).willReturn(true)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue(GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow)
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
        }
    }

    @Test
    fun should_get_Stickers_onboarding_when_available() {
        // Given
        val page = Data.page1.copy(
            id = "op_vignette", isDelayedDisplay = true,
            displayRules = OnboardingTemplates.DisplayRuleDate(LocalDateTime.parse("2021-08-11T10:00:00"))
        )
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(
                    updatePages = listOf(
                        page
                    )
                )
            )
        )
        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(userProfile.getShownOnboardings()).willReturn(emptySet())

        given(remotePilotPdvRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(listOf("12345"))
        )
        val store: Store = mock()
        given(store.id).willReturn("12345")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any()
            )
        ).willReturn(true)
        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(page)
        }
    }

    @Test
    fun should_get_onborading_udapte_when_store_id_condition_fit() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(updatePages = listOf(page1.copy(storeIdCondition = "test")))
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(remotePilotPdvRepo.getPilotPdvList("test")).willReturn(Single.just(listOf("01309")))
        val store: Store = mock()
        given(store.id).willReturn("01309")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding &&
                it.templatesList == listOf(page1.copy(storeIdCondition = "test"))
        }
        verify(userProfile).saveLastVersionCode("1234")
    }

    @Test
    fun should_get_onborading_udapte_when_store_id_condition_not_fit() {
        // Given
        given(remoteOnboardingTemplatesRepo.fetchRemoteOnboardingTemplates()).willReturn(
            Single.just(
                Data.buildOnboardingTemplates(updatePages = listOf(page1.copy(storeIdCondition = "test")))
            )
        )

        given(userProfile.shouldShowOnboarding()).willReturn(false)
        given(remotePilotPdvRepo.getPilotPdvList("test")).willReturn(Single.just(listOf("01308")))
        val store: Store = mock()
        given(store.id).willReturn("01309")
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.getAppOnboarding("1234", "7.2.0").test()

        // Then
        res.assertValue {
            it is NoOnBoardingToShow
        }
        verify(userProfile).saveLastVersionCode("1234")
    }
}
