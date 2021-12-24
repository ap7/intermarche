package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.ui.checkout.shipping.Data.billingAddress
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CheckoutShippingAddressViewModelTest {

    @Mock
    private lateinit var checkoutAddressesUseCase: CheckoutAddressesUseCase

    private lateinit var viewModel: CheckoutShippingAddressViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                emptyList<CandidateUserAddress>() to null
            )
        )
        viewModel = CheckoutShippingAddressViewModel(checkoutAddressesUseCase, mock())
    }

    @Test
    fun should_set_shipping_address_when_it_exists() {
        // Given
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                listOf(
                    CandidateUserAddress(address, true)
                ) to null
            )
        )

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNotNull()
        assertThat(viewModel.deliveryAddress.get()!!.rawAddress).isEqualTo(address)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_get_empty_state_when_no_address_exist_on_server_side() {
        // Given
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                emptyList<CandidateUserAddress>() to null
            )
        )

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.delivery_shipping_address_no_address_state)
        assertThat(emptyState.actions).hasSize(1)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }

    @Test
    fun should_check_billing_address_and_suggest_convert_it_when_no_other_address_is_served_and_billing_is_served() {
        // Given
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                emptyList<CandidateUserAddress>() to billingAddress
            )
        )

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_body)
        assertThat(emptyState.actions).hasSize(2)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_action)
        assertThat(emptyState.actions[1].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }

    @Test
    fun should_be_loading_when_result_not_set_already() {
        // Given
        val returnNothing =
            Single.create<Pair<List<CandidateUserAddress>, BillingAddress?>> { _ -> /* Do nothing */ }
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(returnNothing)

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_and_result_be_null_when_error_occurred() {
        // Given
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.error<Pair<List<CandidateUserAddress>, BillingAddress?>>(
                RuntimeException("Test error")
            )
        )

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.actions).hasSize(1)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.retry)
    }

    @Test
    fun should_callback_to_provided_function_with_current_set_address_when_address_is_set() {
        // Given
        val listener = mock<Listener>()
        viewModel.addListener(listener)
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                listOf(
                    CandidateUserAddress(address, true)
                ) to null
            )
        )
        viewModel.onMainAddressUpdated()

        // When
        viewModel.onEditShippingAddress()

        // Then
        Mockito.verify(listener).onChooseAnotherAddress(eq(address))
    }

    @Test
    fun should_callback_to_provided_function_with_null_address_when_address_not_set() {
        // Given
        val listener = mock<Listener>()
        viewModel.addListener(listener)

        // When
        viewModel.onEditShippingAddress()

        // Then
        Mockito.verify(listener).onChooseAnotherAddress(Mockito.isNull())
    }

    @Test
    fun should_get_empty_state_when_no_address_is_delivered() {
        // Given
        given(checkoutAddressesUseCase.getCandidatesShippingAddresses()).willReturn(
            Single.just(
                listOf(
                    CandidateUserAddress(address, false)
                ) to null
            )
        )

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.delivery_shipping_address_no_delivered_address_state)
        assertThat(emptyState.actions).hasSize(1)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }
}
