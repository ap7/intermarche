package com.intermarche.moninter.ui.checkout

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isNomadismEnabled
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.loyaltyState
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.some
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CashbackViewModelTest {

    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var loyaltyRepository: LoyaltyRepository
    private val accountObservable = PublishSubject.create<Account>()
    @Mock lateinit var sharedPref: SharedPreferences

    lateinit var viewModel: CashbackViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        LocalFeatureFlipping.init(sharedPref)
        given(userProfile.observeAccount()).willReturn(accountObservable.map { some(it) })
        viewModel = CashbackViewModel(userProfile, loyaltyRepository)
    }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_storeId_is_not_loyaltyCard_storeId() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "78912"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1250))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        given(isNomadismEnabled()).willReturn(false)
        // When
        accountObservable.onNext(account)

        // Then
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning.get()).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_not_be_my_fid_store_nor_enabled_when_account_fid_is_absent() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = null)

        // When
        accountObservable.onNext(account)

        // Then
        assertThat(viewModel.isShown.get()).isFalse()
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning.get()).isFalse()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.isValid()).isTrue()
        verifyZeroInteractions(loyaltyRepository)
    }

    @Test
    fun should_be_my_fid_store_with_correct_info_when_account_fid_storeId_is_loyaltyCard_storeId() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1250))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        // When
        accountObservable.onNext(account)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isCashbackPossible.get()).isTrue()
        assertThat(viewModel.isDifferentStoreWarning.get()).isFalse()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_tell_user_store_name_when_it_is_not_drive_store() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "78912"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1250))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        val loyaltyStore = store.copy(id = "78912")
        given(userProfile.getLoyaltyStore()).willReturn(loyaltyStore)

        // When
        accountObservable.onNext(account)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning.get()).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.fidStoreName.get()).isEqualTo(loyaltyStore.fullStoreName)
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(12.5)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_switch_not_be_possible_when_amount_is_0() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 0))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        // When
        accountObservable.onNext(account)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isCashbackPossible.get()).isFalse()
        assertThat(viewModel.isDifferentStoreWarning.get()).isFalse()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.maxCashbackAmount.get()).isEqualTo(.0)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_interprete_user_amount_when_it_is_correct() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 12345))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "12.33"

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.validatedAmount.value).isEqualTo(12.33)
        assertThat(viewModel.amountError.get()).isEqualTo(0)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_set_null_amount_and_error_when_user_input_amount_is_incorrect() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 12345))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "brol"

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_a_valid_amount)
        assertThat(viewModel.isValid()).isFalse()
    }

    @Test
    fun should_set_null_amount_and_error_when_user_input_is_more_than_maxAmount() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1200)) // Balance is €12.00
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "12.01"

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_error_not_enough_balance)
        assertThat(viewModel.isValid()).isFalse()
    }

    @Test
    fun should_still_be_valid_when_user_unchecked_the_switch() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1200)) // Balance is €12.00
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "brol"

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.isCashbackActive.set(false)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_value_be_set_to_0_when_switch_is_off() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1200)) // Balance is €12.00
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "5.0"

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)
        viewModel.isCashbackActive.set(false)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isCashbackActive.get()).isFalse()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.isValid()).isTrue()
    }

    @Test
    fun should_have_initial_value_set_to_max_when_initialMaxValue_is_set_and_it_is_inferior_to_balance() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 1200)) // Balance is €12.00
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)
        viewModel.maxPrefilledValue = 10.0

        // When
        viewModel.isCashbackActive.set(true)

        // Then
        assertThat(viewModel.validatedAmount.value).isEqualTo(10.0)
    }

    @Test
    fun should_have_initial_value_set_to_balance_when_initialMaxValue_is_set_and_it_is_superior_to_balance() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 900)) // Balance is €9.00
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)
        viewModel.maxPrefilledValue = 10.0

        // When
        viewModel.isCashbackActive.set(true)

        // Then
        assertThat(viewModel.validatedAmount.value).isEqualTo(9.0)
    }

    @Test
    fun should_show_minimum_warning_when_minimum_is_reached() {
        // Given
        val account = onlineAccount.copy(storeId = "12345", loyaltyCard = onlineAccount.loyaltyCard!!.copy(storeId = "12345"))
        val loyaltyState = loyaltyState.copy(infos = loyaltyState.infos!!.copy(balance = 12345))
        given(loyaltyRepository.getLoyaltyInfos(eq(onlineAccount.loyaltyCard!!.cardNumber), any(), any(), any(), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        accountObservable.onNext(account)

        val userInput = "12.33"
        viewModel.maxPrefilledValue = 12.0 // Maximum is 12€ (which is < 12.33)

        // When
        viewModel.isCashbackActive.set(true)
        viewModel.usedAmount.set(userInput)

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.amountError.get()).isEqualTo(R.string.cashback_maximum_value)
        assertThat(viewModel.isValid()).isFalse()
    }
}