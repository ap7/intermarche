package com.intermarche.moninter.domain.onboarding

import android.content.SharedPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_CUSTOM_LIST
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_FEATURE_ACCOUNT
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_FEATURE_BOTTOM_BAR
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_FEATURE_DETAIL
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_LIST
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_PRODUCT_ADDITIVES
import com.intermarche.moninter.domain.onboarding.Highlights.HIGHLIGHT_PRODUCT_DETAILS
import com.intermarche.moninter.domain.onboarding.Highlights.STICKERS_MANUAL
import com.intermarche.moninter.domain.utils.capture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Assert
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThat
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import com.intermarche.moninter.utils.any
import org.mockito.ArgumentMatchers.eq
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class IsHighlightShownUseCaseTest {

    @Mock lateinit var onboardingRepository: OnboardingRepository
    @Mock lateinit var userSession: UserSession
    @Mock lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: IsHighlightShownUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        useCase = IsHighlightShownUseCase(onboardingRepository, userSession)
    }

    @Test
    fun should_show_highlight_when_not_seen_yet() {
        // Given
        val key = STICKERS_MANUAL

        given(onboardingRepository.isAlreadyShown(key)).willReturn(false)

        // When
        val res = useCase.canShowHighlight(key)

        //Then
        assertTrue(res)
    }

    @Test
    fun should_not_show_highlight_when_already_seen_yet() {
        // Given
        val key = STICKERS_MANUAL

        given(onboardingRepository.isAlreadyShown(key)).willReturn(true)

        // When
        val res = useCase.canShowHighlight(key)

        //Then
        assertFalse(res)
    }

    @Test
    fun should_show_highlight_when_ff_discoverysmartconso_on() {
        // Given
        val keys = listOf(
                HIGHLIGHT_LIST,
                HIGHLIGHT_CUSTOM_LIST,
                HIGHLIGHT_PRODUCT_DETAILS,
                HIGHLIGHT_PRODUCT_ADDITIVES,
                HIGHLIGHT_FEATURE_DETAIL)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getFeatureDiscoverySmartConsoId()), any())).willReturn(true)
        given(onboardingRepository.isAlreadyShown(any())).willReturn(false)

        // When
        val res = keys.map { useCase.canShowHighlight(it) }

        //Then
        res.forEach {
            assertTrue(it)
        }
    }

    @Test
    fun should_not_show_highlight_when_ff_discoverysmartconso_off() {
        // Given
        val keys = listOf(
                HIGHLIGHT_LIST,
                HIGHLIGHT_CUSTOM_LIST,
                HIGHLIGHT_PRODUCT_DETAILS,
                HIGHLIGHT_PRODUCT_ADDITIVES,
                HIGHLIGHT_FEATURE_DETAIL)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getFeatureDiscoverySmartConsoId()), any())).willReturn(false)

        // When
        val res = keys.map { useCase.canShowHighlight(it) }

        //Then
        res.forEach {
            assertFalse(it)
        }
    }

    @Test
    fun should_show_highlight_when_ff_highlightfeaturesscoreperso_on() {
        // Given
        val keys = listOf(
                HIGHLIGHT_FEATURE_BOTTOM_BAR,
                HIGHLIGHT_FEATURE_ACCOUNT,
                HIGHLIGHT_FEATURE_DETAIL)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getHighlightFeatureScorePersoId()), any())).willReturn(true)
        given(onboardingRepository.isAlreadyShown(any())).willReturn(false)

        // When
        val res = keys.map { useCase.canShowHighlight(it) }

        //Then
        res.forEach {
            assertTrue(it)
        }
    }

    @Test
    fun should_not_show_highlight_when_ff_highlightfeaturesscoreperso_off() {
        // Given
        val keys = listOf(
                HIGHLIGHT_FEATURE_BOTTOM_BAR,
                HIGHLIGHT_FEATURE_ACCOUNT,
                HIGHLIGHT_FEATURE_DETAIL)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getHighlightFeatureScorePersoId()), any())).willReturn(false)

        // When
        val res = keys.map { useCase.canShowHighlight(it) }

        //Then
        res.forEach {
            assertFalse(it)
        }
    }

    @Test
    fun should_show_highlight_when_userconnected() {
        // Given
        val key = STICKERS_MANUAL

        given(userSession.isSignedIn()).willReturn(true)
        given(onboardingRepository.isAlreadyShown(key)).willReturn(false)

        // When
        val res = useCase.canShowHighlight(key, true)

        //Then
        assertTrue(res)
    }

    @Test
    fun should_not_show_highlight_when_userconnectedneedded_an_not_connected() {
        // Given
        val key = STICKERS_MANUAL

        given(userSession.isSignedIn()).willReturn(false)

        // When
        val res = useCase.canShowHighlight(key, true)

        //Then
        assertFalse(res)
    }

    @Test
    fun should_store_seen_flag() {
        // Given
        // When
        useCase.hasSeenHighlight(STICKERS_MANUAL)

        // Then
        val arg: ArgumentCaptor<Highlights> = ArgumentCaptor.forClass(Highlights::class.java)

        Mockito.verify(onboardingRepository).seen(capture(arg))
        Assert.assertEquals(STICKERS_MANUAL, arg.value)
    }

}