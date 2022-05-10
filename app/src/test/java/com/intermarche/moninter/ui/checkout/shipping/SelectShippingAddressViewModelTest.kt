package com.intermarche.moninter.ui.checkout.shipping

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import junit.framework.Assert.assertEquals
import junit.framework.Assert.assertNotNull
import junit.framework.Assert.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SelectShippingAddressViewModelTest {

    private val testDispatcher = TestCoroutineDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @JvmField
    @Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    lateinit var checkoutAddressesUseCase: CheckoutAddressesUseCase

    @Mock
    lateinit var upsertShippingAddressInteractor: UpsertShippingAddressInteractor

    private lateinit var viewModel: SelectShippingAddressViewModel

    @Before
    fun setUp() = runBlocking {
        ItmSchedulers.initForTests()
        given(checkoutAddressesUseCase.getOtherShippingAddress()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.OtherShippingAddress(
                    null, emptyList()
                )
            )
        )
        viewModel =
            SelectShippingAddressViewModel(
                checkoutAddressesUseCase,
                upsertShippingAddressInteractor,
                testDispatcher
            )
    }

    @Test
    fun should_fetch_addresses_successfully_when_response_success_with_no_address() =
        runBlockingTest {
            // Given
            val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
                .OtherShippingAddress(null, emptyList())
            given(checkoutAddressesUseCase.getOtherShippingAddress())
                .willReturn(Result.success(shippingAddresses))

            // When
            viewModel.fetchUserAddresses()

            // Then
            val addresses = viewModel.addresses
            assertThat(addresses).hasSize(0)
        }

    @Test
    fun should_show_1_result_when_response_success_with_1_address() = runBlockingTest {
        // Given
        val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
            .OtherShippingAddress(null, listOf(address to true))
        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.success(shippingAddresses))

        // When
        viewModel.fetchUserAddresses()

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(1)
        assertThat(addresses[0].address.rawAddress).isEqualTo(address)
    }

    @Test
    fun should_select_1_result_of_2_when_response_success_with_2_addresses() = runBlockingTest {
        // Given
        val address2 = address.copy(7897897)
        val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
            .OtherShippingAddress(
                null,
                listOf(
                    address to true,
                    address2 to true
                )
            )
        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.success(shippingAddresses))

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
    fun should_select_1_result_of_2_when_user_interacted() = runBlockingTest {
        // Given
        val address2 = address.copy(7897897)
        val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
            .OtherShippingAddress(
                null,
                listOf(
                    address to true, address2 to true
                )
            )

        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.success(shippingAddresses))

        given(upsertShippingAddressInteractor.execute(any(), any(), any(), any())).willReturn(
            Completable.complete()
        )

        // When
        viewModel.fetchUserAddresses()
        viewModel.addresses[1].onClick(null)

        // Then
        val addresses = viewModel.addresses
        assertThat(addresses).hasSize(2)
        assertThat(addresses[0].address.rawAddress).isEqualTo(address)
        assertThat(addresses[0].isSelected.get()).isFalse()
        assertThat(addresses[1].address.rawAddress).isEqualTo(address2)
        assertThat(addresses[1].isSelected.get()).isTrue()
    }

    @Test
    fun should_not_be_loading_when_result_error() = runBlockingTest {
        // Given
        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.failure(RuntimeException("Test error")))

        // When
        viewModel.fetchUserAddresses()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_not_be_loading_when_result_success() = runBlockingTest {
        // Given
        val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
            .OtherShippingAddress(null, emptyList())
        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.success(shippingAddresses))

        // When
        viewModel.fetchUserAddresses()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_upsert_user_address_with_favorite_set_when_select_an_address() = runBlockingTest {
        // Given
        val address2 = address.copy(7897897)

        val shippingAddresses = CheckoutAddressesUseCase.CandidateShippingAddress
            .OtherShippingAddress(
                null,
                listOf(
                    address to true,
                    address2 to true
                )
            )

        given(checkoutAddressesUseCase.getOtherShippingAddress())
            .willReturn(Result.success(shippingAddresses))

        given(
            upsertShippingAddressInteractor.execute(
                eq(address.id),
                eq(address.label),
                eq(true),
                eq(address.addressInfo)
            )
        ).willReturn(Completable.complete())

        // When
        viewModel.fetchUserAddresses()
        viewModel.addresses[0].onClick(null)

        // Then
        verify(upsertShippingAddressInteractor).execute(
            eq(address.id),
            eq(address.label),
            eq(true),
            eq(address.addressInfo)
        )
    }

    @Test
    fun should_redirect_to_edit_address_on_edit_pressed() {
        // Given
        val address2 = address.copy(7897897)
        viewModel.isRestrictedToCurrentStore = false

        // When
        viewModel.onEdit(address2)

        // Then
        val redirection =
            viewModel.actionGoTo.getEventValue() as? SelectShippingAddressRedirection.EditAddress

        assertNotNull(redirection)
        assertEquals(address2, redirection?.address)
        assertTrue(redirection?.isRestrictedToCurrentStore == false)
    }

    @Test
    fun should_redirect_to_create_address_on_create_pressed() {
        // Given
        val address2 = address.copy(7897897)
        viewModel.isRestrictedToCurrentStore = false

        // When
        viewModel.onOptionsItemSelected(R.id.create_address)

        // Then
        val redirection =
            viewModel.actionGoTo.getEventValue() as? SelectShippingAddressRedirection.CreateAddress

        assertNotNull(redirection)
        assertTrue(redirection?.isRestrictedToCurrentStore == false)
    }
}
