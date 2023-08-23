package com.intermarche.moninter.ui.checkout.delivery.rectifyaddress

import android.os.Build
import app.cash.turbine.test
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.addressAutoCompleteFixture
import com.intermarche.moninter.domain.account.address.fixtureInvalid
import com.intermarche.moninter.domain.account.address.fixtureSupplement
import com.intermarche.moninter.domain.account.address.noStreetNumberFixture
import com.intermarche.moninter.domain.account.address.streetNumberFixture
import com.intermarche.moninter.domain.account.address.userAddressFixture
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.GlobalScope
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
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class RectifyAddressViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    val editShippingAddressesUseCase: EditShippingAddressUseCase = mock()

    private lateinit var viewModel: RectifyAddressViewModel

    @Before
    fun setup() {
        viewModel = RectifyAddressViewModel(
            editShippingAddressesUseCase,
            mock(),
            GlobalScope,
            testDispatcher,
        )
    }

    @Test
    fun should_redirect_edit_address_when_empty_suggestions() = runTest(testDispatcher) {
        // Given
        val suggestions = emptyList<AddressAutoComplete>()
        val invalidAddress = userAddressFixture.fixtureInvalid()

        // Then
        viewModel.singleEvent.test {
            // When
            viewModel.startRectifyAddress(invalidAddress, suggestions)

            val event = awaitItem()
            assertTrue(event is RectifyAddressViewModel.SingleEvent.EditAddress)
            assertEquals(
                invalidAddress,
                (event as RectifyAddressViewModel.SingleEvent.EditAddress).address,
            )
        }
    }

    @Test
    fun should_redirect_show_rectify_address_form_when_suggestions() = runTest(testDispatcher) {
        // Given
        val suggestions = listOf(addressAutoCompleteFixture)
        val invalidAddress = userAddressFixture.fixtureInvalid().fixtureSupplement()

        // When
        viewModel.startRectifyAddress(invalidAddress, suggestions)

        // Then
        assertNotNull(viewModel.state.value)
        viewModel.state.value?.apply {
            assertFalse(addressError)
            assertNull(selectedAddress)
            assertEquals("Bat 1", supplement)
            assertFalse(isSuggestionsExpanded)
            assertFalse(isLoading)
        }
    }

    @Test
    fun should_select_rectification_suggestion() = runTest(testDispatcher) {
        // Given
        val suggestion = addressAutoCompleteFixture
        val enrichAddress = addressAutoCompleteFixture.copy(
            supplements = listOf("Bat A"),
            checksum = "new-checksum",
        )
        val suggestions = listOf(suggestion)
        val invalidAddress = userAddressFixture.fixtureInvalid()

        given(
            editShippingAddressesUseCase.enrichWithSupplements(eq(suggestion)),
        )
            .willReturn(enrichAddress)

        viewModel.startRectifyAddress(invalidAddress, suggestions)

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        assertNotNull(viewModel.state.value)
        viewModel.state.value?.apply {
            assertFalse(addressError)
            assertEquals(enrichAddress, selectedAddress)
            assertEquals(listOf("Bat A"), supplements)
            assertFalse(isSuggestionsExpanded)
            assertFalse(isLoading)
            assertTrue(this.suggestions?.find { it.first == selectedAddress } != null)
        }
    }

    @Test
    fun should_propose_street_numbers_when_many() = runTest(testDispatcher) {
        // Given
        val suggestion = addressAutoCompleteFixture.noStreetNumberFixture()
        val invalidAddress = userAddressFixture.fixtureInvalid()

        given(editShippingAddressesUseCase.expandStreetNumbers(eq(suggestion))).willReturn(
            listOf(
                addressAutoCompleteFixture.streetNumberFixture("1"),
                addressAutoCompleteFixture.streetNumberFixture("2"),
                addressAutoCompleteFixture.streetNumberFixture("3"),
            ),
        )

        viewModel.startRectifyAddress(invalidAddress, listOf(suggestion))

        // When
        viewModel.onSelectSuggestion(suggestion)

        // Then
        assertNotNull(viewModel.state.value)
        viewModel.state.value?.apply {
            assertEquals(4, suggestions?.size)
        }
    }

    @Test
    fun should_show_error_when_no_suggestion_selected() = runTest(testDispatcher) {
        // Given
        val suggestions = listOf(addressAutoCompleteFixture)
        val invalidAddress = userAddressFixture.fixtureInvalid()

        viewModel.startRectifyAddress(invalidAddress, suggestions)

        // When
        viewModel.onClickValidateAddress()

        // Then
        assertNotNull(viewModel.state.value)

        viewModel.state.value?.apply {
            assertTrue(addressError)
            assertFalse(isLoading)
        }
    }
}
