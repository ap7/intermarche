@file:OptIn(ExperimentalCoroutinesApi::class)

package com.intermarche.moninter.ui.checkout.recap

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.willReturn

@RunWith(MockitoJUnitRunner::class)
class RecapAddressViewModelTest {
    val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Mock
    private lateinit var recapUseCase: RecapUseCase

    lateinit var viewModel: RecapAddressViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
        viewModel = RecapAddressViewModel(mock(), mock(), recapUseCase, mock(), testDispatcher)
    }

    @Test
    fun should_sms_optin_visible_when_ff_on() {
        runTest {
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalSmsNotificationId()),
                    any(),
                ),
            ).willReturn { true }
            advanceUntilIdle()

            Truth.assertThat(viewModel.isPrepareConfiramationVisibile.get()).isTrue()
        }
    }

    @Test
    fun should_sms_optin_on_when_ff_on_and_user_has_phone() {
        runTest {
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalSmsNotificationId()),
                    any(),
                ),
            ).willReturn { true }

            given(recapUseCase.phoneNumber).willReturn { "1234123" }
            advanceUntilIdle()

            Truth.assertThat(viewModel.isPrepareConfiramationVisibile.get()).isTrue()
            Truth.assertThat(viewModel.isPrepareConfirmationOn.get()).isTrue()
        }
    }

    @Test
    fun should_sms_optin_off_when_ff_on_and_user_has_no_phone() {
        runTest {
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalSmsNotificationId()),
                    any(),
                ),
            ).willReturn { true }

            given(recapUseCase.phoneNumber).willReturn { null }
            advanceUntilIdle()

            Truth.assertThat(viewModel.isPrepareConfiramationVisibile.get()).isTrue()
            Truth.assertThat(viewModel.isPrepareConfirmationOn.get()).isFalse()
        }
    }

    @Test
    fun should_sms_optin_be_gone_when_ff_off() {
        runTest {
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalSmsNotificationId()),
                    any(),
                ),
            ).willReturn { false }

            advanceUntilIdle()

            Truth.assertThat(viewModel.isPrepareConfiramationVisibile.get()).isFalse()
        }
    }
}
