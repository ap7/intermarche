package com.intermarche.moninter.ui.account.management.address

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
@OptIn(ExperimentalCoroutinesApi::class)
class AddressFreeEntryViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    private val editShippingAddressUseCase: EditShippingAddressUseCase = mock()

    private lateinit var viewModel: AddressFreeEntryViewModel

    @Before
    fun setup() {
        viewModel = AddressFreeEntryViewModel(
            editShippingAddressUseCase = editShippingAddressUseCase,
            done = {},
            retrieveLocation = {},
            scope = AddressFreeEntryScope.ACCOUNT,
            viewModelScope = TestScope(testDispatcher),
            backgroundDispatcher = testDispatcher,
        )
    }

    @Test
    fun should_start_hidden() = runTest {
        // Then
        assertNull(viewModel.state.value)
    }

    @Test
    fun should_fetch_cities_on_expand() = runTest(testDispatcher) {
        // Given
        val zipcode = "02430"
        val city = "GAUCHY"

        viewModel.show()
        viewModel.onChangeZipcode(zipcode)

        given(editShippingAddressUseCase.citiesForZipCode(eq(zipcode))).willReturn(listOf(city))

        // when
        viewModel.onToggleCityOptions()

        // Then
        assertEquals(
            listOf(city to LabelHolder.StringData(city)),
            viewModel.state.value?.cityOptions,
        )
    }

    @Test
    fun should_require_fields_on_validate() = runTest {
        // Given
        viewModel.show()

        // when
        viewModel.onClickValidate()

        // Then
        assertTrue(viewModel.state.value?.errorAddressLine == true)
        assertTrue(viewModel.state.value?.errorCity == true)
        assertTrue(viewModel.state.value?.errorPostalCode == true)
    }

    @Test
    fun should_close_on_valid() = runTest {
        // Given
        val street = "2 rue Louis Faidherbe"
        val zipcode = "02430"
        val city = "GAUCHY"

        given(editShippingAddressUseCase.citiesForZipCode(eq(zipcode))).willReturn(listOf(city))

        viewModel.show()
        viewModel.onChangeMainAddress(street)
        viewModel.onChangeZipcode(zipcode)
        viewModel.onToggleCityOptions()
        viewModel.onSelectCity(city)

        // When
        viewModel.onClickValidate()

        // Then
        assertNull(viewModel.state.value)
    }
}
