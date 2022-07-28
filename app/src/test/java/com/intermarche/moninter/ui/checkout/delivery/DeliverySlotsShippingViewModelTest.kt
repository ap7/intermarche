package com.intermarche.moninter.ui.checkout.delivery

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.EditShippingAddressUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.checkout.shipping.Data
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DeliverySlotsShippingViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var checkoutAddressesUseCase: CheckoutAddressesUseCase
    @Mock
    lateinit var editShippingAddressesUseCase: EditShippingAddressUseCase

    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Mock
    lateinit var tagManager: TagManager

    private lateinit var viewModel: DeliverySlotsShippingViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefs)
        viewModel = DeliverySlotsShippingViewModel(
            checkoutAddressesUseCase,
            editShippingAddressesUseCase,
            tagManager,
            testDispatcher
        )
    }

    @Test
    fun should_set_shipping_address_when_it_exists() = runTest {
        // Given
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(Data.address)
            )
        )

        // When
        viewModel.getCandidateShippingAddresses()

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.OK, type)
            assertFalse(isLoading)
        }
    }

    @Test
    fun should_get_empty_state_when_no_address_exist_on_server_side() = runTest {
        // Given
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.None
            )
        )

        // When
        viewModel.getCandidateShippingAddresses()

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.EMPTY_STATE, type)
            assertFalse(isLoading)
            assertNotNull(emptyStateModel)
            assertEquals(
                R.string.delivery_shipping_address_no_delivered_address_state,
                emptyStateModel?.titleRes
            )
            assertEquals(
                R.string.delivery_shipping_address_add_address,
                emptyStateModel?.primaryActionLabelRes
            )
        }
    }

    @Test
    fun should_check_billing_address_and_suggest_convert_it_when_no_other_address_is_served_and_billing_is_served() =
        runTest {

            // Given
            given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
                Result.success(
                    CheckoutAddressesUseCase.CandidateShippingAddress.BillingAddress(Data.address)
                )
            )

            // When
            viewModel.getCandidateShippingAddresses()

            // Then
            viewModel.state.value.apply {
                assertEquals(DeliverySlotsShippingUiState.Type.EMPTY_STATE, type)
                assertFalse(isLoading)
                assertNotNull(emptyStateModel)
                assertEquals(
                    R.string.delivery_shipping_address_convert_billing_address_title,
                    emptyStateModel?.titleRes
                )
                assertEquals(
                    R.string.delivery_shipping_address_convert_billing_address_body,
                    emptyStateModel?.descRes
                )
                assertEquals(
                    R.string.delivery_shipping_address_convert_billing_address_action,
                    emptyStateModel?.primaryActionLabelRes
                )
                assertEquals(
                    R.string.delivery_shipping_address_add_address,
                    emptyStateModel?.secondaryActionLabelRes
                )
            }
        }

    @Test
    fun should_not_be_loading_and_result_be_null_when_error_occurred() = runTest {
        // Given
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.failure(Exception())
        )

        // When
        viewModel.getCandidateShippingAddresses()

        // Then
        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.EMPTY_STATE, type)
            assertFalse(isLoading)
            assertNotNull(emptyStateModel)
            assertEquals(
                R.string.retry,
                emptyStateModel?.secondaryActionLabelRes
            )
        }
    }

    @Test
    fun should_ask_verify_address() = runTest {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getAddressRectificationId()),
                any()
            )
        ).willReturn(true)

        val userAddress =
            Data.address.let { it.copy(addressInfo = it.addressInfo.copy(isValid = false)) }
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(userAddress)
            )
        )

        given(editShippingAddressesUseCase.addressAutoComplete(any()))
            .willReturn(Result.success(emptyList()))

        // When
        viewModel.getCandidateShippingAddresses()

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.SHOULD_VERIFY, type)
            assertFalse(isLoading)
        }
    }

    @Test
    fun should_not_verify_address_when_autocomplete_unavailable() = runTest {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getAddressRectificationId()),
                any()
            )
        ).willReturn(true)

        val userAddress =
            Data.address.let { it.copy(addressInfo = it.addressInfo.copy(isValid = false)) }
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(userAddress)
            )
        )

        given(editShippingAddressesUseCase.addressAutoComplete(any()))
            .willReturn(Result.failure(Exception()))

        // When
        viewModel.getCandidateShippingAddresses()

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.OK, type)
            assertFalse(isLoading)
        }
    }

    @Test
    fun should_select_rectification_suggestion() = runTest {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getAddressRectificationId()),
                any()
            )
        ).willReturn(true)

        val userAddress =
            Data.address.let { it.copy(addressInfo = it.addressInfo.copy(isValid = false)) }
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(userAddress)
            )
        )
        val suggestion = com.intermarche.moninter.ui.account.Data.addressAutoComplete
        given(editShippingAddressesUseCase.addressAutoComplete(any()))
            .willReturn(Result.success(listOf(suggestion)))

        BDDMockito.given(editShippingAddressesUseCase.addressSupplements(eq(suggestion)))
            .willReturn(listOf("Bat A"))

        viewModel.getCandidateShippingAddresses()
        viewModel.onClickVerifyAddress()

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.VERIFY, type)
            assertFalse(addressError)
            assertEquals(suggestion, selectedAddress)
            assertEquals(listOf("Bat A"), supplements)
            assertFalse(isSuggestionsExpanded)
            assertFalse(isLoading)
        }
    }

    @Test
    fun should_propose_street_numbers_when_many() = runTest { // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getAddressRectificationId()),
                any()
            )
        ).willReturn(true)

        val userAddress =
            Data.address.let { it.copy(addressInfo = it.addressInfo.copy(isValid = false)) }
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(userAddress)
            )
        )

        val suggestion = com.intermarche.moninter.ui.account.Data.addressAutoComplete.copy(
            streetNumber = "",
            streetNumberList = listOf("1", "2", "3")
        )
        given(editShippingAddressesUseCase.addressAutoComplete(any()))
            .willReturn(Result.success(listOf(suggestion)))

        given(editShippingAddressesUseCase.expandStreetNumbers(eq(suggestion))).willReturn(
            listOf(
                com.intermarche.moninter.ui.account.Data.addressAutoComplete
                    .copy(streetNumber = "1", streetNumberList = listOf("1")),
                com.intermarche.moninter.ui.account.Data.addressAutoComplete
                    .copy(streetNumber = "2", streetNumberList = listOf("2")),
                com.intermarche.moninter.ui.account.Data.addressAutoComplete
                    .copy(streetNumber = "3", streetNumberList = listOf("3")),
            )
        )

        viewModel.getCandidateShippingAddresses()
        viewModel.onClickVerifyAddress()

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.VERIFY, type)
            assertEquals(4, suggestions?.size)
        }
    }

    @Test
    fun should_show_error_when_no_suggestion_selected() = runTest {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getAddressRectificationId()),
                any()
            )
        ).willReturn(true)

        val userAddress =
            Data.address.let { it.copy(addressInfo = it.addressInfo.copy(isValid = false)) }
        given(checkoutAddressesUseCase.fetchCandidatesShippingAddresses()).willReturn(
            Result.success(
                CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress(userAddress)
            )
        )

        given(editShippingAddressesUseCase.addressAutoComplete(any()))
            .willReturn(
                Result.success(
                    listOf(
                        com.intermarche.moninter.ui.account.Data.addressAutoComplete
                    )
                )
            )

        viewModel.getCandidateShippingAddresses()
        viewModel.onClickVerifyAddress()

        // When
        viewModel.onClickValidateAddress()

        // Then
        viewModel.state.value.apply {
            assertEquals(DeliverySlotsShippingUiState.Type.VERIFY, type)
            assertTrue(addressError)
            assertFalse(isLoading)
        }
    }
}
