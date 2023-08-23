package com.intermarche.moninter.ui.account.management

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.address.UserAddresses
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.management.address.AccountAddressesViewModel
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.account.management.address.ShippingUserAddressViewModel
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.ui.shared.viewmodel.ActionListHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountAddressesViewModelTest {

    @Mock
    private lateinit var addressesRepository: UserAddressesRepository

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    private lateinit var viewModel: AccountAddressesViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(addressesRepository.getUserAddresses(eq(false))).willReturn(
            Single.just(
                UserAddresses(
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        viewModel = AccountAddressesViewModel(addressesRepository, onlinePreferences)
    }

    @Test
    fun should_show_headers_billing_address_and_shipping_empty_view_when_billing_address_exists_and_delivery_does_not() {
        // Given
        val userAddresses = UserAddresses(listOf(address), emptyList())
        given(addressesRepository.getUserAddresses(eq(false))).willReturn(Single.just(userAddresses))
        given(onlinePreferences.getAccount()).willReturn(Data.onlineAccount)

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.addressItems).hasSize(4)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).rawAddress).isEqualTo(
            Data.onlineAccount.address,
        )

        assertThat(viewModel.addressItems[2]).isInstanceOf(ActionListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ActionListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(EmptyStateViewModel::class.java)
    }

    @Test
    fun should_show_contents_when_all_addresses_are_present() {
        // Given
        val address1 = address
        val address2 = address.copy(id = 98765)
        val address3 = address.copy(id = 88888)
        val userAddresses = UserAddresses(listOf(address1), listOf(address2, address3))
        given(addressesRepository.getUserAddresses(eq(false))).willReturn(Single.just(userAddresses))
        given(onlinePreferences.getAccount()).willReturn(Data.onlineAccount)

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.addressItems).hasSize(5)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).rawAddress).isEqualTo(
            Data.onlineAccount.address,
        )

        assertThat(viewModel.addressItems[2]).isInstanceOf(ActionListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ActionListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[3] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(
            address2,
        )

        assertThat(viewModel.addressItems[4]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[4] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(
            address3,
        )
    }

    @Test
    fun should_be_loading_when_result_not_yield_already() {
        // Given
        given(addressesRepository.getUserAddresses(eq(false)))
            .willReturn(
                Single.create { _ ->
                    /* Never yield result */
                },
            )

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_when_result_yields_error() {
        // Given
        given(addressesRepository.getUserAddresses(eq(false)))
            .willReturn(Single.error(RuntimeException("Test emptyState")))

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_show_local_address_and_error_state_when_ws_call_failed() {
        // Given
        given(addressesRepository.getUserAddresses(eq(false))).willReturn(
            Single.error(
                RuntimeException("Test error"),
            ),
        )
        given(onlinePreferences.getAccount()).willReturn(Data.onlineAccount)

        // When
        viewModel.fetchData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()

        assertThat(viewModel.addressItems).hasSize(4)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).rawAddress).isEqualTo(
            Data.onlineAccount.address,
        )

        assertThat(viewModel.addressItems[2]).isInstanceOf(ActionListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ActionListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(EmptyStateViewModel::class.java)
        assertThat((viewModel.addressItems[3] as EmptyStateViewModel).titleRes).isEqualTo(R.string.error_unexpected)
    }

    @Test
    fun should_refresh_trigger_data_fetching() {
        // Given
        val address1 = address
        val address2 = address.copy(id = 98765)
        val address3 = address.copy(id = 88888)
        val userAddresses = UserAddresses(listOf(address1), listOf(address2, address3))
        given(addressesRepository.getUserAddresses(eq(false))).willReturn(Single.just(userAddresses))
        given(onlinePreferences.getAccount()).willReturn(Data.onlineAccount)

        // When
        viewModel.refresh()

        // Then
        assertThat(viewModel.addressItems).hasSize(5)

        assertThat(viewModel.addressItems[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_addresses_billing_address)

        assertThat(viewModel.addressItems[1]).isInstanceOf(BillingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[1] as BillingUserAddressViewModel).rawAddress).isEqualTo(
            Data.onlineAccount.address,
        )

        assertThat(viewModel.addressItems[2]).isInstanceOf(ActionListHeaderViewModel::class.java)
        assertThat((viewModel.addressItems[2] as ActionListHeaderViewModel).title).isEqualTo(R.string.account_addresses_delivery_addresses)

        assertThat(viewModel.addressItems[3]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[3] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(
            address2,
        )

        assertThat(viewModel.addressItems[4]).isInstanceOf(ShippingUserAddressViewModel::class.java)
        assertThat((viewModel.addressItems[4] as ShippingUserAddressViewModel).address.rawAddress).isEqualTo(
            address3,
        )
    }
}
