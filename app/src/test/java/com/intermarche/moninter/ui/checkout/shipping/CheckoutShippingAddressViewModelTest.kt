package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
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

    @Mock private lateinit var userAddressesRepository: UserAddressesRepository

    private lateinit var viewModel: CheckoutShippingAddressViewModel


    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(emptyList()))
        viewModel = CheckoutShippingAddressViewModel(userAddressesRepository)
    }


    @Test
    fun should_set_shipping_address_when_it_exists() {
        // Given
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(listOf(
                CandidateUserAddress(address, true)
        )))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNotNull()
        assertThat(viewModel.deliveryAddress.get().rawAddress).isEqualTo(address)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_get_empty_state_when_no_address_exist_on_server_side() {
        // Given
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(emptyList()))
        given(userAddressesRepository.getBillingAddress()).willReturn(billingAddress)
        given(userAddressesRepository.isAvailableForCurrentStore(eq(billingAddress.city), eq(billingAddress.zipCode)))
                .willReturn(Single.just(false))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.emptyState.get().titleRes).isEqualTo(R.string.delivery_shipping_address_no_address_state)
        assertThat(viewModel.emptyState.get().actions).hasSize(1)
        assertThat(viewModel.emptyState.get().actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }


    @Test
    fun should_check_billing_address_and_suggest_convert_it_when_no_other_address_is_served_and_billing_is_served() {
        // Given
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(emptyList()))
        given(userAddressesRepository.getBillingAddress()).willReturn(billingAddress)
        given(userAddressesRepository.isAvailableForCurrentStore(eq(billingAddress.city), eq(billingAddress.zipCode)))
                .willReturn(Single.just(true))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.emptyState.get().titleRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_title)
        assertThat(viewModel.emptyState.get().infoRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_body)
        assertThat(viewModel.emptyState.get().actions).hasSize(2)
        assertThat(viewModel.emptyState.get().actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_convert_billing_address_action)
        assertThat(viewModel.emptyState.get().actions[1].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }

    @Test
    fun should_be_loading_when_result_not_set_already() {
        // Given
        val returnNothing = Single.create<List<CandidateUserAddress>> { _ -> /* Do nothing */ }
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(returnNothing)

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_and_result_be_null_when_error_occurred() {
        // Given
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.error<List<CandidateUserAddress>>(RuntimeException("Test error")))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.emptyState.get().actions).hasSize(1)
        assertThat(viewModel.emptyState.get().actions[0].actionRes).isEqualTo(R.string.retry)
    }

    @Test
    fun should_callback_to_provided_function_with_current_set_address_when_address_is_set() {
        // Given
        val listener = mock<Listener>()
        viewModel.addListener(listener)
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(listOf(
                CandidateUserAddress(address, true)
        )))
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
        given(userAddressesRepository.getShippableAddressesForCurrentStore()).willReturn(Single.just(listOf(
                CandidateUserAddress(address, false)
        )))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.emptyState.get().titleRes).isEqualTo(R.string.delivery_shipping_address_no_delivered_address_state)
        assertThat(viewModel.emptyState.get().actions).hasSize(1)
        assertThat(viewModel.emptyState.get().actions[0].actionRes).isEqualTo(R.string.delivery_shipping_address_add_address)
    }

}