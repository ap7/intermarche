package com.intermarche.moninter.ui.checkout.shipping

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SelectShippingAddressViewModelTest {

    @Mock lateinit var userAddressesRepository: UserAddressesRepository

    private lateinit var viewModel: SelectShippingAddressViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), emptyList())))
        viewModel = SelectShippingAddressViewModel(userAddressesRepository)
    }

    @Test
    fun should_fetch_addresses_successfully_when_response_success_with_no_address() {
        // Given
        val shippingAddresses = emptyList<UserAddress>()
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), shippingAddresses)))

        // When
        viewModel.fetchUserAddresses()

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(0)
    }

    @Test
    fun should_show_1_result_when_response_success_with_1_address() {
        // Given
        val shippingAddresses = listOf(address)
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), shippingAddresses)))

        // When
        viewModel.fetchUserAddresses()

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(1)
        assertThat(addresses[0].address.rawAddress).isEqualTo(address)
    }

    @Test
    fun should_select_1_result_of_2_when_response_success_with_2_addresses() {
        // Given
        val address2 = address.copy(7897897)
        val shippingAddresses = listOf(address, address2)
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), shippingAddresses)))

        // When
        viewModel.fetchUserAddresses()
        viewModel.selectedAddress = address
        viewModel.selectedAddress = address2

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(2)
        assertThat(addresses[0].address.rawAddress).isEqualTo(address)
        assertThat(addresses[0].isSelected.get()).isFalse()
        assertThat(addresses[1].address.rawAddress).isEqualTo(address2)
        assertThat(addresses[1].isSelected.get()).isTrue()
    }

    @Test
    fun should_select_1_result_of_2_when_user_interacted() {
        // Given
        val address2 = address.copy(7897897)
        val shippingAddresses = listOf(address, address2)
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), shippingAddresses)))

        // When
        viewModel.fetchUserAddresses()
        viewModel.selectedAddress = address
        viewModel.addresses[1].onClick()

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(2)
        assertThat(addresses[0].address.rawAddress).isEqualTo(address)
        assertThat(addresses[0].isSelected.get()).isFalse()
        assertThat(addresses[1].address.rawAddress).isEqualTo(address2)
        assertThat(addresses[1].isSelected.get()).isTrue()
    }

    @Test
    fun should_be_loading_when_result_not_arrived_yet() {
        // Given
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.create { /* Do not emit */ })

        // When
        viewModel.fetchUserAddresses()

        // Then
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_when_result_error() {
        // Given
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.error(RuntimeException("Test error")))

        // When
        viewModel.fetchUserAddresses()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_not_be_loading_when_result_success() {
        // Given
        given(userAddressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), emptyList())))

        // When
        viewModel.fetchUserAddresses()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }
}