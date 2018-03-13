package com.intermarche.moninter.ui.account.management

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.management.AccountAddressesViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class AccountAddressesViewModelTest {

    @Mock private lateinit var addressesRepository: UserAddressesRepository
    private lateinit var viewModel: AccountAddressesViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(addressesRepository.getUserAddresses()).willReturn(Single.just(UserAddresses(emptyList(), emptyList())))
        viewModel = AccountAddressesViewModel(addressesRepository)
    }

    @Test
    fun should_notify_listener_when_listener_is_set_on_click() {
        // Given
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.onClickCompleteAccount()

        // Then
        verify(listener).onGotoCompleteAccount()
    }


    @Test
    fun should_fetch_user_addresses_when_available_on_repository() {
        // Given
        val userAddresses = UserAddresses(emptyList(), emptyList())
        given(addressesRepository.getUserAddresses()).willReturn(Single.just(userAddresses))

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isGlobalEmptyView.get()).isTrue()
    }

    @Test
    fun should_show_headers_billing_address_and_shipping_empty_view_when_billing_address_exists_and_delivery_does_not() {
        // Given
        val userAddresses = UserAddresses(listOf(address), emptyList())
        given(addressesRepository.getUserAddresses()).willReturn(Single.just(userAddresses))

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isGlobalEmptyView.get()).isFalse()
        assertThat(viewModel.addressItems).hasSize(4)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).address.rawAddress).isEqualTo(address)

        assertThat(viewModel.addressItems[2]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(EmptyStateViewModel::class.java)

    }

    @Test
    fun should_show_contents_when_all_addresses_are_present() {
        // Given
        val address1 = address
        val address2 = address.copy(id = 98765)
        val address3 = address.copy(id = 88888)
        val userAddresses = UserAddresses(listOf(address1), listOf(address2, address3))
        given(addressesRepository.getUserAddresses()).willReturn(Single.just(userAddresses))

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isGlobalEmptyView.get()).isFalse()
        assertThat(viewModel.addressItems).hasSize(5)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).address.rawAddress).isEqualTo(address1)

        assertThat(viewModel.addressItems[2]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[3] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(address2)

        assertThat(viewModel.addressItems[4]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[4] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(address3)
    }

    @Test
    fun should_be_loading_when_result_not_yield_already() {
        // Given
        given(addressesRepository.getUserAddresses()).willReturn(Single.create { _ -> /* Never yield result */ })

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_be_loading_when_result_yields_error() {
        // Given
        given(addressesRepository.getUserAddresses()).willReturn(Single.error(RuntimeException("Test error")))

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }
}