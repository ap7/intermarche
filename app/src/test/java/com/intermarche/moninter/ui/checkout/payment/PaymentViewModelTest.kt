package com.intermarche.moninter.ui.checkout.payment

import android.content.SharedPreferences
import android.os.Build
import android.widget.CompoundButton
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.apptentive.android.sdk.debug.Assert.assertFalse
import com.apptentive.android.sdk.debug.Assert.assertNotNull
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException
import com.intermarche.moninter.domain.checkout.ValidationExceptionalPaymentRecommended
import com.intermarche.moninter.domain.checkout.ValidationOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.order.OrderBadRequestException
import com.intermarche.moninter.domain.order.OrderExceptionalPaymentRecommended
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.shipping.Data.billingAddress
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PaymentViewModelTest {

    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var paymentMethodUseCase: PaymentMethodUseCase

    @Mock
    private lateinit var itmReductionsUseCase: UseItmReductionsUseCase

    @Mock
    private lateinit var totalCommandUseCase: TotalCommandUseCase

    @Mock
    private lateinit var checkoutAddressesUseCase: CheckoutAddressesUseCase

    @Mock
    private lateinit var paymentUseCase: PaymentUseCase

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    @Mock
    lateinit var incidentsUseCase: IncidentsUseCase

    @Mock
    private lateinit var validator: FormValidator
    lateinit var viewModel: PaymentViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        given(incidentsUseCase.fetchIncidentByType(PEL)).willReturn(
            Single.error(
                NoSuchElementException()
            )
        )
        given(userProfile.observeAccount()).willReturn(Observable.empty())
        given(totalCommandUseCase.totalPayable).willReturn(Observable.just(20.0))
        given(totalCommandUseCase.count).willReturn(4)
        given(totalCommandUseCase.savings).willReturn(0.0)
        given(checkoutAddressesUseCase.getCheckoutAddresses()).willReturn(
            Single.just(
                Triple(
                    billingAddress,
                    null,
                    null
                )
            )
        )

        given(itmReductionsUseCase.getVouchersAvailableAmount()).willReturn(Single.just(0.0))

        viewModel = PaymentViewModel(
            userProfile,
            itmReductionsUseCase,
            paymentMethodUseCase = paymentMethodUseCase,
            totalCommandUseCase = totalCommandUseCase,
            checkoutAddressesUseCase = checkoutAddressesUseCase,
            paymentUseCase = paymentUseCase,
            resources = AndroidResources(RuntimeEnvironment.application),
            getCheckoutStockChangedUseCase = mock(), formValidator = validator,
            chooseDeliveryUseCase = mock(),
            shoppingCartSummary = mock(),
            recapUseCase = mock(),
            orderRecapUseCase = mock(),
            shoppingCart = mock(),
            incidentsUseCase = incidentsUseCase,
            backgroundDispatcher = testDispatcher
        )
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
    fun should_display_error_when_tos_and_payment_not_valid() {
        // Given
        given(validator.validateForm()).willReturn(false)

        // When
        viewModel.validate()

        // Then
        assertTrue(viewModel.termsOfService.hasTosError.get())
        // payment is handled by
    }

    @Test
    fun should_be_valid_when_validator_says_it_is_valid_and_details_are_valid_too() {
        // Given
        given(validator.validateForm()).willReturn(true)
        viewModel.termsOfService.isTosChecked.value = true
        viewModel.paymentMethodViewModel.selectedPaymentType = ONLINE

        // When
        val result = viewModel.validate()

        // Then
        assertThat(result).isTrue()
    }

    @Test
    fun should_not_be_valid_when_validator_says_it_is_valid_but_details_are_not_valid() {
        // Given
        given(validator.validateForm()).willReturn(true)

        // When
        val result = viewModel.validate()

        // Then
        assertThat(result).isFalse()
    }

    @Test
    fun should_cta_activated_at_start() {
        viewModel.footerViewModel.isValid.observeForever { }

        // Cta activated by default
        assertTrue(viewModel.footerViewModel.isValid.value == true)
    }

    @Test
    fun should_cta_activated_when_tos_and_payment_valid() {
        // Given
        val viewMock = mock<CompoundButton>()
        viewModel.footerViewModel.isValid.observeForever { }

        // Then
        val paymentMethodViewModel = viewModel.paymentMethodViewModel

        // When
        paymentMethodViewModel.selectedPaymentType = DELIVERY

        // Then
        assertFalse(viewModel.footerViewModel.isValid.value == true)

        // When
        viewModel.termsOfService.onCheckedChanged(viewMock, true)

        // Then
        assertTrue(viewModel.termsOfService.isTosChecked.value == true)
        assertTrue(paymentMethodViewModel.isValid.value == true)
        assertTrue(viewModel.footerViewModel.isValid.value == true)
    }

    @Test
    fun should_propose_par_when_drive_and_error_online_not_recommended_on_order() = runTest(testDispatcher) {
        // Given
        given(paymentMethodUseCase.fallbackPaymentOption).willReturn(Data.paymentOption)
        given(paymentUseCase.placeOrderOnline(any())).willReturn(
            Result.failure(
                OrderOnlinePaymentNotRecommendedException(
                    OrderBadRequestException(
                        BadRequestException(
                            errorBody = "",
                            throwable = Exception(),
                            message = "",
                            code = "ONLINE_PAYMENT_NOT_SUPPORTED",
                            traceId = "abcd123"
                        )
                    )
                )
            )
        )
        // given a valid online payment page.
        given(validator.validateForm()).willReturn(true)
        viewModel.termsOfService.isTosChecked.value = true
        viewModel.paymentMethodViewModel.selectedPaymentType = ONLINE
        given(paymentMethodUseCase.isOnlinePayment).willReturn(true)

        // When
        viewModel.order()

        // Then
        val error = viewModel.state.value.errorPaymentFallback
        assertNotNull(error)
        println(error)
        assertEquals("abcd123", error?.traceId)
    }

    @Test
    fun should_not_propose_par_when_no_fallback_and_error_online_not_recommended_on_order() = runTest(testDispatcher) {
        // Given
        given(paymentMethodUseCase.fallbackPaymentOption).willReturn(null)
        given(paymentUseCase.placeOrderOnline(any())).willReturn(
            Result.failure(
                OrderOnlinePaymentNotRecommendedException(
                    OrderBadRequestException(
                        BadRequestException(
                            errorBody = "",
                            throwable = Exception(),
                            message = "",
                            code = "ONLINE_PAYMENT_NOT_SUPPORTED",
                            traceId = "abcd123"
                        )
                    )
                )
            )
        )

        // given a valid online payment page.
        given(validator.validateForm()).willReturn(true)
        viewModel.termsOfService.isTosChecked.value = true
        viewModel.paymentMethodViewModel.selectedPaymentType = ONLINE
        given(paymentMethodUseCase.isOnlinePayment).willReturn(true)

        // When
        viewModel.order()

        // Then
        val errorPaymentFallback = viewModel.state.value.errorPaymentFallback
        assertNull(errorPaymentFallback)

        val error = viewModel.state.value.error
        assertNotNull(error)
        assertEquals("abcd123", error?.traceId)
    }

    @Test
    fun should_propose_exceptional_par_when_drive_and_error_exceptional_recommended_on_order() =
        runTest(testDispatcher) {
            // Given
            given(paymentMethodUseCase.exceptionalFallbackPaymentOption)
                .willReturn(Data.paymentOption)
            given(paymentUseCase.placeOrderOnline(any())).willReturn(
                Result.failure(
                    OrderExceptionalPaymentRecommended(
                        BadRequestException(
                            errorBody = "",
                            throwable = Exception(),
                            message = "",
                            code = "EXCEPTIONAL_PAYMENT_RECOMMENDED",
                            traceId = "abcd123"
                        ),
                        null
                    )
                )
            )
            // given a valid online payment page.
            given(validator.validateForm()).willReturn(true)
            viewModel.termsOfService.isTosChecked.value = true
            viewModel.paymentMethodViewModel.selectedPaymentType = ONLINE
            given(paymentMethodUseCase.isOnlinePayment).willReturn(true)

            // When
            viewModel.order()

            // Then
            val error = viewModel.state.value.errorPaymentFallback
            assertNotNull(error)
            assertEquals("abcd123", error?.traceId)
        }

    @Test
    fun should_propose_par_when_drive_and_error_online_not_recommended_on_validate() {
        // Given
        given(paymentMethodUseCase.fallbackPaymentOption).willReturn(Data.paymentOption)

        // When
        viewModel.handlePaymentError(
            ValidationOnlinePaymentNotRecommendedException(
                ValidationBadRequestException(
                    BadRequestException(
                        errorBody = "",
                        throwable = Exception(),
                        message = "",
                        code = "REFUSED_PAYMENT_CARD",
                        traceId = "abcd123"
                    )
                )
            )
        )
        // Then
        val error = viewModel.state.value.errorPaymentFallback
        assertNotNull(error)
        assertEquals("abcd123", error?.traceId)
    }

    @Test
    fun should_not_propose_paiement_a_reception_when_no_fallback_payment_option_available() {
        // Given
        given(paymentMethodUseCase.fallbackPaymentOption).willReturn(null)

        // When
        viewModel.handlePaymentError(
            ValidationOnlinePaymentNotRecommendedException(
                ValidationBadRequestException(
                    BadRequestException(
                        errorBody = "",
                        throwable = Exception(),
                        message = "",
                        code = "REFUSED_PAYMENT_CARD",
                        traceId = "abcd123"
                    )
                )
            )
        )

        // Then
        val errorPaymentFallback = viewModel.state.value.errorPaymentFallback
        assertNull(errorPaymentFallback)

        val error = viewModel.state.value.error
        assertNotNull(error)
        assertEquals("abcd123", error?.traceId)
    }

    @Test
    fun should_propose_exceptional_par_when_drive_and_error_exceptional_recommended_on_validate() {
        // Given
        given(paymentMethodUseCase.exceptionalFallbackPaymentOption).willReturn(Data.paymentOption)

        // When
        viewModel.handlePaymentError(
            ValidationExceptionalPaymentRecommended(
                BadRequestException(
                    errorBody = "",
                    throwable = Exception(),
                    message = "",
                    code = "EXCEPTIONAL_PAYMENT_RECOMMENDED",
                    traceId = "abcd123"
                ),
                null
            )
        )
        // Then
        val error = viewModel.state.value.errorPaymentFallback
        assertNotNull(error)
        assertEquals("abcd123", error?.traceId)
    }
}
