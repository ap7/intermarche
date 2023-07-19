package com.intermarche.moninter.ui.account.management.address

import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.addressAutoCompleteFixture
import com.intermarche.moninter.domain.account.address.noStreetNumberFixture
import com.intermarche.moninter.domain.account.address.streetNumberFixture
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.anyLong
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
@OptIn(ExperimentalCoroutinesApi::class)
class EditShippingAddressViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var editShippingAddressUseCase: EditShippingAddressUseCase

    @Mock
    lateinit var tagManager: TagManager

    private lateinit var viewModel: EditShippingAddressViewModel

    private val completionOutputFlow = MutableSharedFlow<List<AddressAutoComplete>>()
    private val isSuggestionsLoadingFlow = MutableSharedFlow<Boolean>()

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)

        given(editShippingAddressUseCase.country).willReturn(Account.Country("FRA", "France"))
    }

    suspend fun initViewModel() {
        given(editShippingAddressUseCase.autoCompleteAddressFlow(any(), anyLong()))
            .willReturn(completionOutputFlow to isSuggestionsLoadingFlow)
        viewModel = EditShippingAddressViewModel(
            editShippingAddressUseCase,
            tagManager,
            AddressFreeEntryScope.ACCOUNT,
            testDispatcher
        )
    }

    @Test
    fun should_prefill_with_old_address() = runTest(testDispatcher) {
        // Given
        initViewModel()

        val testAddress = Data.address

        // When
        viewModel.setInitialState(testAddress, isActiveAddress = true)

        // Then
        viewModel.state.value.apply {
            assertEquals(0, id)
            assertEquals("Principal", label)
            assertEquals("33 rue du chemin vert\n75001 Paris", address)
            assertEquals("33 rue du chemin vert 75001 Paris", addressInput)
            assertEquals("BP 467", supplement)
            assertTrue(isFlat == true)
            assertTrue(hasElevator)
            assertEquals(Floor.FLOOR_2, floorSelectedOption)
            assertEquals("Digicode", digiCode)
            assertEquals("Caution !", comment)
            assertTrue(needRectification)
            assertEquals(R.string.account_address_edit_need_rectification, addressMainErrorMessage)
        }
    }

    @Test
    fun should_prefill_with_old_valid_address() = runTest(testDispatcher) {
        // Given
        initViewModel()

        val testAddress =
            Data.address.copy(addressInfo = Data.address.addressInfo.copy(isValid = true))

        // When
        viewModel.setInitialState(testAddress, isActiveAddress = true)

        // Then
        viewModel.state.value.apply {
            assertEquals(0, id)
            assertEquals("Principal", label)
            assertEquals("33 rue du chemin vert\n75001 Paris", address)
            assertEquals("33 rue du chemin vert 75001 Paris", addressInput)
            assertEquals("BP 467", supplement)
            assertEquals(
                AddressAutoComplete(
                    postalCode = "75001",
                    city = "Paris",
                    streetNumber = "",
                    streetName = "33 rue du chemin vert",
                    country = "FRA",
                    streetId = "",
                    longitude = null,
                    latitude = null,
                    checksum = "",
                ),
                selectedAddress
            )
            assertTrue(isFlat == true)
            assertTrue(hasElevator)
            assertEquals(Floor.FLOOR_2, floorSelectedOption)
            assertEquals("Digicode", digiCode)
            assertEquals("Caution !", comment)
            assertFalse(needRectification)
            assertNull(addressMainErrorMessage)
        }
    }

    @Test
    fun should_update_label() = runTest(testDispatcher) {
        // Given
        initViewModel()

        viewModel.onChangeLabel("Test")
        assertEquals("Test", viewModel.state.value.label)
    }

    @Test
    fun should_start_completion_on_click() = runTest(testDispatcher) {
        // Given
        initViewModel()

        // When
        viewModel.onClickAddressInput()

        // Then
        viewModel.state.value.apply {
            assertNotNull(suggestions)
        }
    }

    @Test
    fun should_update_ui_on_select_suggestion() = runTest(testDispatcher) {
        // Given
        initViewModel()

        val suggestion = addressAutoCompleteFixture
        val expectedAddress = addressAutoCompleteFixture.copy(
            supplements = listOf("Bat A"),
            checksum = "new-checksum"
        )
        given(
            editShippingAddressUseCase.enrichWithSupplements(eq(suggestion))
        )
            .willReturn(expectedAddress)

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.state.value.apply {
            assertNull(suggestions)
            assertEquals(expectedAddress, selectedAddress)
            assertEquals(listOf("Bat A"), supplements)
            assertEquals("123 Avenue de la République\n92230 Châtillon", address)
            assertNull(addressMainErrorMessage)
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
            )
        )

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        viewModel.state.value.apply {
            assertEquals(4, suggestions?.size)
            assertNull(viewModel.addressFreeEntryViewModel.state.value)
        }
    }

    @Test
    fun should_handle_close_suggestions() = runTest(testDispatcher) {
        // Given
        initViewModel()
        viewModel.onClickAddressInput()

        // When
        viewModel.onClickCloseSuggestions()

        // Then
        viewModel.state.value.apply {
            assertNull(suggestions)
            assertNull(viewModel.addressFreeEntryViewModel.state.value)
        }
    }

    @Test
    fun should_validate_fields() = runTest(testDispatcher) {
        // Given
        initViewModel()

        // When
        viewModel.onValidate()

        // Then
        // verify(editShippingAddressUseCase, never()).saveAddress(any(), any(), any())
        viewModel.state.value.apply {
            assertTrue(labelError)
            assertEquals(R.string.account_address_edit_need_rectification, addressMainErrorMessage)
            assertTrue(isFlatError)
        }
    }

    @Test
    fun should_save_and_quit() = runTest(testDispatcher) {
        // Given
        initViewModel()
        given(editShippingAddressUseCase.enrichWithSupplements(any())).willReturn(null)
        viewModel.onValidate()

        // When
        viewModel.onChangeLabel("Test")
        viewModel.onSelectSuggestion(addressAutoCompleteFixture)
        viewModel.onSelectIsFlat(false)

        // Then

        given(
            editShippingAddressUseCase.saveAddress(
                eq(0),
                eq("Test"),
                eq(addressAutoCompleteFixture),
                any(),
                eq(false),
                eq(false),
                any(),
                any(),
                any(),
                eq(false)
            )
        ).willReturn(Result.success(Unit))
        viewModel.onValidate()

        verify(tagManager).sendSavedShippingAddress()
    }

    @Test
    fun should_delete_and_quit() = runTest(testDispatcher) {
        // Given
        initViewModel()
        val testAddress = Data.address.copy(id = 1)
        viewModel.setInitialState(testAddress, isActiveAddress = false)

        // When
        viewModel.onDelete()

        // Then
        given(editShippingAddressUseCase.deleteAddress(eq(1))).willReturn(Result.success(Unit))
        verify(tagManager).sendDeleteShippingAddress()
    }

    @Test
    fun should_show_address_not_found_popup_when_click() = runTest(testDispatcher) {
        // Given
        initViewModel()

        // When
        viewModel.onSelectSuggestion(EditShippingAddressViewModel.dummyAddressNotFound)

        // Then
        viewModel.state.value.apply {
            assertNotNull(addressNotFoundError)
            assertEquals(
                R.string.account_address_edit_address_not_found_title,
                addressNotFoundError?.titleRes
            )
            assertEquals(
                R.string.account_address_edit_address_not_found_message,
                addressNotFoundError?.messageRes
            )
            assertNotNull(addressNotFoundError?.primaryAction)
            assertNotNull(addressNotFoundError?.secondaryAction)
        }
    }
}
