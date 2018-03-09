package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Maybe
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.isNull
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
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(Maybe.empty())
        viewModel = CheckoutShippingAddressViewModel(userAddressesRepository)
    }


    @Test
    fun should_set_shipping_address_when_it_exists() {
        // Given
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(Maybe.just(address))

        // When
        viewModel.fetchDefaultAddress()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNotNull()
        assertThat(viewModel.deliveryAddress.get().rawAddress).isEqualTo(address)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_get_no_address_when_it_does_not_exist_on_server_side() {
        // Given
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(Maybe.empty())

        // When
        viewModel.fetchDefaultAddress()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_be_loading_when_result_not_set_already() {
        // Given
        val behaviorAddress = BehaviorSubject.create<UserAddress>()
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(behaviorAddress.singleElement())

        // When
        viewModel.fetchDefaultAddress()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_and_result_be_null_when_error_occurred() {
        // Given
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(Maybe.error<UserAddress>(RuntimeException("Test error")))

        // When
        viewModel.fetchDefaultAddress()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_not_override_manual_set_deliveryAddress_when_default_address_was_fetched_late() {
        // Given
        given(userAddressesRepository.getFirstShippingAddressForUserStore()).willReturn(Maybe.just(address))
        val userSetAddress = address.copy(id = 84657)
        viewModel.updateAddress(userSetAddress)

        // When
        viewModel.fetchDefaultAddress()

        // Then
        assertThat(viewModel.deliveryAddress.get()).isNotNull()
        assertThat(viewModel.deliveryAddress.get().rawAddress).isEqualTo(userSetAddress)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_callback_to_provided_function_with_current_set_address_when_address_is_set() {
        // Given
        viewModel.listener = mock()
        viewModel.updateAddress(address)

        // When
        viewModel.onEditShippingAddress()

        // Then
        Mockito.verify(viewModel.listener!!).onEditDeliveryAddress(eq(address))
    }

    @Test
    fun should_callback_to_provided_function_with_null_address_when_address_not_set() {
        // Given
        viewModel.listener = mock()

        // When
        viewModel.onEditShippingAddress()

        // Then
        Mockito.verify(viewModel.listener!!).onEditDeliveryAddress(isNull())
    }

}