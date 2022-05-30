package com.intermarche.moninter.ui.checkout

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.checkout.payment.CashbackViewModel
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.capture
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.times
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class CashbackViewModelTest {

    @Mock
    private lateinit var reductionsUseCase: UseItmReductionsUseCase

    @Mock
    lateinit var sharedPref: SharedPreferences

    val testDispatcher: TestDispatcher = StandardTestDispatcher()

    lateinit var viewModel: CashbackViewModel

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPref)
    }

    private fun givenLoyalty(
        hasLoyalty: Boolean = true,
        isLoyaltyUsableOnCurrentStore: Boolean = true,
        balance: Double = 12.5,
        usableReductionAmount: Double = 19.0
    ) {
        given(reductionsUseCase.hasLoyaltyCard()).willReturn(hasLoyalty)
        given(reductionsUseCase.isLoyaltyUsableOnCurrentStore()).willReturn(
            isLoyaltyUsableOnCurrentStore
        )
        given(reductionsUseCase.getAvailableBalance()).willReturn(Single.just(balance))
        given(reductionsUseCase.usableReductionAmount).willReturn(
            Observable.just(
                usableReductionAmount
            )
        )
    }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_storeId_is_not_loyaltyCard_storeId() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty(isLoyaltyUsableOnCurrentStore = false)

            // When
            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // Then
            assertThat(viewModel.isCashbackPossible.get()).isFalse()
            assertThat(viewModel.isDifferentStoreWarning).isTrue()
            assertThat(viewModel.isCashbackActive.get()).isFalse()
            assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
            assertThat(viewModel.isValid()).isTrue()
        }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_is_absent() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty(hasLoyalty = false)

            // When
            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // Then
            assertThat(viewModel.isShown).isFalse()
            assertThat(viewModel.isValid()).isTrue()
        }

    @Test
    fun should_be_my_fid_store_with_correct_info_when_account_fid_storeId_is_loyaltyCard_storeId() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty()

            // When
            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // Then
            assertThat(viewModel.isShown).isTrue()
            assertThat(viewModel.isCashbackPossible.get()).isTrue()
            assertThat(viewModel.isDifferentStoreWarning).isFalse()
            assertThat(viewModel.isCashbackActive.get()).isFalse()
            assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
            assertThat(viewModel.isValid()).isTrue()
        }

    @Test
    fun should_switch_not_be_possible_when_amount_is_0() = runTest {
        // Given
        givenLoyalty(balance = 0.0)

        // When
        viewModel = CashbackViewModel(reductionsUseCase)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning).isFalse()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(.0)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_interprete_user_amount_when_it_is_correct() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty()

            val userInput = "12.33"

            viewModel = CashbackViewModel(reductionsUseCase)
            //           advanceTimeBy(1000)
            advanceUntilIdle()

            // When

            viewModel.isCashbackActive.set(true)
            viewModel.usedAmount.set(userInput)
            viewModel.onUsedAmountChanged(userInput)
            advanceUntilIdle()

            // Then
            assertThat(viewModel.isShown).isTrue()
            assertThat(viewModel.amountError.get()).isEqualTo(0)
            assertThat(viewModel.isValid()).isTrue()

            val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
            verify(reductionsUseCase, times(2)).setLoyaltyCashback(capture(arg))

            assertEquals(12.33, arg.allValues.last(), 0.001)
        }

    @Test
    fun should_set_null_amount_and_error_when_user_input_amount_is_incorrect() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty()

            val userInput = "brol"

            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // When

            viewModel.isCashbackActive.set(true)
            viewModel.usedAmount.set(userInput)
            launch {
                viewModel.onUsedAmountChanged(userInput)
            }
            advanceUntilIdle()
            assertThat(viewModel.isShown).isTrue()
            assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_a_valid_amount)
            assertThat(viewModel.isValid()).isFalse()
            // Then
        }

    @Test
    fun should_set_null_amount_and_error_when_user_input_is_more_than_maxAmount() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty(balance = 10.0)

            val userInput = "20.0"

            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // When

            viewModel.isCashbackActive.set(true)
            viewModel.usedAmount.set(userInput)
            viewModel.onUsedAmountChanged(userInput)
            advanceUntilIdle()

            // Then
            assertThat(viewModel.isShown).isTrue()
            assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_enough_balance)
            assertThat(viewModel.isValid()).isFalse()
        }

    @Test
    fun should_still_be_valid_when_user_unchecked_the_switch() = runTest(testDispatcher) {
        // Given
        givenLoyalty()

        val userInput = "brol"

        viewModel = CashbackViewModel(reductionsUseCase)
        advanceUntilIdle()

        // When

        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.isCashbackActive.set(false)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_value_be_set_to_0_when_switch_is_off() = runTest(testDispatcher) {
        // Given
        givenLoyalty()

        val userInput = "8.0"

        viewModel = CashbackViewModel(reductionsUseCase)
        advanceUntilIdle()

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.onActiveChanged(true)
        advanceUntilIdle()
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)
        viewModel.isCashbackActive.set(false)
        viewModel.onActiveChanged(false)
        advanceUntilIdle()

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.isValid()).isTrue()

        val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        verify(reductionsUseCase, times(4)).setLoyaltyCashback(capture(arg))

        assertEquals(0.0, arg.allValues.last(), 0.001)
    }

    @Test
    fun should_have_initial_value_set_to_balance_when_initialMaxValue_is_set_and_it_is_superior_to_balance() =
        runTest(testDispatcher) {
            // Given
            givenLoyalty(balance = 9.0, usableReductionAmount = 10.0)
            viewModel = CashbackViewModel(reductionsUseCase)
            advanceUntilIdle()

            // When
            viewModel.isCashbackActive.set(true)
            viewModel.onActiveChanged(true)
            advanceUntilIdle()

            // Then
            val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
            verify(reductionsUseCase, times(2)).setLoyaltyCashback(capture(arg))

            assertEquals(9.0, arg.allValues.last(), 0.001)
        }

    @Test
    fun should_show_minimum_warning_when_minimum_is_reached() = runTest(testDispatcher) {
        // Given
        givenLoyalty(balance = 15.0, usableReductionAmount = 12.0)
        viewModel = CashbackViewModel(reductionsUseCase)
        advanceUntilIdle()

        val userInput = "12.33"

        given(reductionsUseCase.setLoyaltyCashback(any())).willThrow(
            UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class.java
        )

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)

        advanceUntilIdle()
        advanceTimeBy(1000)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_maximum_value)
        assertThat(viewModel.isValid()).isFalse()
    }
}
