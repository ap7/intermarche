package com.intermarche.moninter.ui.account.management.address.autocomplete

import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.addressAutoCompleteFixture
import com.intermarche.moninter.domain.account.address.noStreetNumberFixture
import com.intermarche.moninter.domain.account.address.streetNumberFixture
import com.intermarche.moninter.ui.account.management.address.AddressFreeEntryScope
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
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
@OptIn(ExperimentalCoroutinesApi::class)
class AutoCompleteAddressViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var editShippingAddressUseCase: EditShippingAddressUseCase

    private lateinit var viewModel: AutoCompleteAddressViewModel

    private val completionOutputFlow = MutableSharedFlow<List<AddressAutoComplete>>()
    private val isSuggestionsLoadingFlow = MutableSharedFlow<Boolean>()

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        BDDMockito.given(editShippingAddressUseCase.country)
            .willReturn(Account.Country("FRA", "France"))
    }

    private suspend fun initViewModel() {
        BDDMockito.given(
            editShippingAddressUseCase.autoCompleteAddressFlow(
                any(),
                BDDMockito.anyLong(),
            ),
        ).willReturn(completionOutputFlow to isSuggestionsLoadingFlow)
        viewModel = AutoCompleteAddressViewModel(
            editShippingAddressUseCase = editShippingAddressUseCase,
            scope = AddressFreeEntryScope.ACCOUNT,
            courbeIsoUrl = "",
            backgroundDispatcher = testDispatcher,
        )
    }

    @Test
    fun should_update_ui_on_select_suggestion() = runTest(testDispatcher) {
        // Given
        initViewModel()

        val suggestion = addressAutoCompleteFixture
        val expectedAddress = addressAutoCompleteFixture.copy(
            supplements = listOf("Bat A"),
            checksum = "new-checksum",
        )
        given(
            editShippingAddressUseCase.enrichWithSupplements(eq(suggestion)),
        ).willReturn(expectedAddress)

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.uiState.value.apply {
            assertEquals(expectedAddress, selectedAddress)
            assertEquals(listOf("Bat A"), supplements)
            assertEquals("123 Avenue de la République\n92230 Châtillon", address)
            assertEquals("123 Avenue de la République 92230 Châtillon", addressInput)
        }
    }

    @Test
    fun should_propose_street_numbers_when_many() = runTest(testDispatcher) {
        // Given
        initViewModel()

        val suggestion = addressAutoCompleteFixture.noStreetNumberFixture()

        given(editShippingAddressUseCase.expandStreetNumbers(eq(suggestion))).willReturn(
            listOf(
                addressAutoCompleteFixture.streetNumberFixture("1"),
                addressAutoCompleteFixture.streetNumberFixture("2"),
                addressAutoCompleteFixture.streetNumberFixture("3"),
            ),
        )

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.uiState.value.apply {
            assertEquals(4, suggestions.size)
            assertNull(viewModel.addressFreeEntryViewModel.state.value)
        }
    }

    @Test
    fun should_show_address_not_found_popup_when_click() = runTest(testDispatcher) {
        // Given
        initViewModel()

        // When
        viewModel.onSelectSuggestion(AutoCompleteAddressViewModel.dummyAddressNotFound)

        // Then
        viewModel.uiState.value.apply {
            assertNotNull(addressNotFoundError)
            assertEquals(
                R.string.account_address_edit_address_not_found_title,
                addressNotFoundError?.titleRes,
            )
            assertEquals(
                R.string.account_address_edit_address_not_found_message,
                addressNotFoundError?.messageRes,
            )
            assertNotNull(addressNotFoundError?.primaryAction)
            assertNotNull(addressNotFoundError?.secondaryAction)
        }
    }
}
