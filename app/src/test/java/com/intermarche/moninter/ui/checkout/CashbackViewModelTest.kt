package com.intermarche.moninter.ui.checkout

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isNomadismEnabled
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data.loyaltyState
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.checkout.payment.CashbackViewModel
import com.intermarche.moninter.utils.*
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CashbackViewModelTest {

    @Mock private lateinit var reductionsUseCase: UseItmReductionsUseCase
    @Mock lateinit var sharedPref: SharedPreferences

    lateinit var viewModel: CashbackViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPref)
    }

    private fun givenLoyalty(
            hasLoyalty: Boolean = true,
            isLoyaltyUsableOnCurrentStore: Boolean = true,
            balance: Double = 12.5,
            usableReductionAmount: Double = 19.0) {
        given(reductionsUseCase.hasLoyaltyCard()).willReturn(hasLoyalty)
        given(reductionsUseCase.isLoyaltyUsableOnCurrentStore()).willReturn(isLoyaltyUsableOnCurrentStore)
        given(reductionsUseCase.getAvailableBalance()).willReturn(Single.just(balance))
        given(reductionsUseCase.usableReductionAmount).willReturn(Observable.just(usableReductionAmount))
        given(sharedPref.getBoolean(eq(FeatureFlippingConfig.getMarketplacev2Id()), any())).willReturn(true)
    }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_storeId_is_not_loyaltyCard_storeId() {
        // Given
        givenLoyalty(isLoyaltyUsableOnCurrentStore = false)

        // When
        viewModel = CashbackViewModel(reductionsUseCase)

        // Then
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_is_absent() {
        // Given
        givenLoyalty(hasLoyalty = false)

        // When
        viewModel = CashbackViewModel(reductionsUseCase)

        // Then
        assertThat(viewModel.isShown).isFalse()
        assertThat(viewModel.isValid()).isTrue()
    }


    @Test
    fun should_be_my_fid_store_with_correct_info_when_account_fid_storeId_is_loyaltyCard_storeId() {
        // Given
        givenLoyalty()

        // When
        viewModel = CashbackViewModel(reductionsUseCase)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isCashbackPossible.get()).isTrue()
        assertThat(viewModel.isDifferentStoreWarning).isFalse()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_switch_not_be_possible_when_amount_is_0() {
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
    fun should_interprete_user_amount_when_it_is_correct() {
        // Given
        givenLoyalty()

        val userInput = "12.33"

        viewModel = CashbackViewModel(reductionsUseCase)

        // When

        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.amountError.get()).isEqualTo(0)
        assertThat(viewModel.isValid()).isTrue()

        val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        verify(reductionsUseCase, times(2)).setLoyaltyCashback(capture(arg))

        assertEquals(12.33, arg.allValues.last(), 0.001)
    }

    @Test
    fun should_set_null_amount_and_error_when_user_input_amount_is_incorrect() {
        // Given
        givenLoyalty()

        val userInput = "brol"

        viewModel = CashbackViewModel(reductionsUseCase)

        // When

        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_a_valid_amount)
        assertThat(viewModel.isValid()).isFalse()
    }

    @Test
    fun should_set_null_amount_and_error_when_user_input_is_more_than_maxAmount() {
        // Given
        givenLoyalty(balance = 10.0)

        val userInput = "20.0"

        viewModel = CashbackViewModel(reductionsUseCase)

        // When

        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_enough_balance)
        assertThat(viewModel.isValid()).isFalse()
    }


    @Test
    fun should_still_be_valid_when_user_unchecked_the_switch() {
        // Given
        givenLoyalty()

        val userInput = "brol"

        viewModel = CashbackViewModel(reductionsUseCase)

        // When

        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.isCashbackActive.set(false)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isValid()).isTrue()
    }


    @Test
    fun should_value_be_set_to_0_when_switch_is_off() {
        // Given
        givenLoyalty()

        val userInput = "8.0"

        viewModel = CashbackViewModel(reductionsUseCase)

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.onActiveChanged(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)
        viewModel.isCashbackActive.set(false)
        viewModel.onActiveChanged(false)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.isValid()).isTrue()

        val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        verify(reductionsUseCase, times(4)).setLoyaltyCashback(capture(arg))

        assertEquals(0.0, arg.allValues.last(), 0.001)
    }

    @Test
    fun should_have_initial_value_set_to_balance_when_initialMaxValue_is_set_and_it_is_superior_to_balance() {
        // Given
        givenLoyalty(balance = 9.0, usableReductionAmount = 10.0)
        viewModel = CashbackViewModel(reductionsUseCase)

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.onActiveChanged(true)

        // Then
        val arg: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        verify(reductionsUseCase, times(2)).setLoyaltyCashback(capture(arg))

        assertEquals(9.0, arg.allValues.last(), 0.001)
    }

    @Test
    fun should_show_minimum_warning_when_minimum_is_reached() {
        // Given
        givenLoyalty(balance = 15.0, usableReductionAmount = 12.0)
        viewModel = CashbackViewModel(reductionsUseCase)

        val userInput = "12.33"

        given(reductionsUseCase.setLoyaltyCashback(any())).willThrow(UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class.java)
        viewModel = CashbackViewModel(reductionsUseCase)

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.onUsedAmountChanged(userInput)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_maximum_value)
        assertThat(viewModel.isValid()).isFalse()
    }

}
