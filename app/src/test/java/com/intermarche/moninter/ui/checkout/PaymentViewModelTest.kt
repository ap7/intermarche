package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import com.intermarche.moninter.ui.store.delivery.Data as CheckoutData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class PaymentViewModelTest {

    @Mock private lateinit var loyaltyRepository: LoyaltyRepository
    @Mock private lateinit var discountViewModel: DiscountCodeRepository
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var checkoutViewModel: CheckoutViewModel
    @Mock private lateinit var tosViewModel: TermsOfServiceViewModel
    @Mock private lateinit var validator: FormValidator
    lateinit var viewModel: PaymentViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        given(userProfile.observeAccount()).willReturn(Observable.empty())
        given(checkoutViewModel.form).willReturn(CheckoutViewModel.CheckoutFormModel(null, mock())
                                                         .apply { pickedDeliveryMethod = CheckoutData().domain.drive24Option })
        viewModel = PaymentViewModel(checkoutViewModel = checkoutViewModel,
                                     userProfile = userProfile,
                                     loyaltyRepository = loyaltyRepository,
                                     discountRepository = discountViewModel,
                                     formValidator = validator,
                                     couponInteractor = mock(),
                                     resources = AndroidResources(RuntimeEnvironment.application))
    }

    @Test
    fun should_update_billing_address_when_it_changes() {
        // Given
        val accountSubject = BehaviorSubject.create<Optional<Account>>()
        given(userProfile.observeAccount()).willReturn(accountSubject)

        // When
        viewModel.subscribeToBillingAddressChanges()
        accountSubject.onNext(some(onlineAccount))

        // Then
        assertThat(viewModel.billingAddress.get()!!.rawAddress).isEqualTo(onlineAccount.address)
    }

    @Test
    fun should_update_payment_details_when_cashback_value_changed() {
        // Given
        val olderDetails = viewModel.paymentDetails.get()

        // When
        viewModel.cashback.validatedAmount.onNext(14.5)

        // Then
        val newerDetails = viewModel.paymentDetails.get()
        assertThat(newerDetails).isNotSameAs(olderDetails)
    }

    @Test
    fun should_not_be_valid_when_validator_says_it_is_not() {
        // Given
        given(validator.validateForm()).willReturn(false)

        // When
        val result = viewModel.validate()

        // Then
        assertThat(result).isFalse()
    }

    @Test
    fun should_be_valid_when_validator_says_it_is_valid_and_details_are_valid_too() {
        // Given
        given(validator.validateForm()).willReturn(true)
        val paymentDetails = mock<PaymentDetailsViewModel>()
        given(paymentDetails.isValid).willReturn(true)
        given(tosViewModel.validateTos()).willReturn(true)
        viewModel.paymentDetails.set(paymentDetails)

        // When
        val result = viewModel.validate()

        // Then
        assertThat(result).isTrue()
    }

    @Test
    fun should_not_be_valid_when_validator_says_it_is_valid_but_details_are_not_valid() {
        // Given
        given(validator.validateForm()).willReturn(true)
        val paymentDetails = mock<PaymentDetailsViewModel>()
        given(paymentDetails.isValid).willReturn(false)
        viewModel.paymentDetails.set(paymentDetails)

        // When
        val result = viewModel.validate()

        // Then
        assertThat(result).isFalse()
    }

    @Test
    fun should_impose_max_cashback_amount_to_basket_minus_1_euro_when_initializing_cashback() {
        // Given
        given(checkoutViewModel.totalPayable).willReturn(127.0)

        // When
        viewModel.refreshPaymentSummary()
        val initialMaxValue = viewModel.cashback.maxPrefilledValue

        // Then
        assertThat(initialMaxValue).isEqualTo(126.0)
    }
}
