package com.intermarche.moninter.data.network.account.util

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.account.address.addressAutoCompleteFixture
import com.intermarche.moninter.domain.account.address.addressSupplementFixture
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class GeolocationRepositoryTest {
    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Mock
    lateinit var geolocationApi: GeolocationApi

    lateinit var repository: GeolocationRepository

    @Before
    fun setup() {
        repository = GeolocationRepositoryImpl(geolocationApi, testDispatcher)
    }

    @Test
    fun should_fetch_address_autocomplete() = runTest(testDispatcher) {
        // Given
        val search = "avenue"
        val country = Account.Country("FRA", "France métropolitaine")
        given(geolocationApi.getAddressesAutocomplete(eq(search), eq(country.code)))
            .willReturn(
                listOf(
                    Data.addressJsonManyStreetNumbers,
                    Data.addressJsonIncomplete,
                    Data.addressJsonInvalid2,
                    Data.addressJsonValid,
                ),
            )

        // When
        val res = repository.addressAutoComplete(search, country)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(2, res.getOrNull()?.size)
        assertEquals(Data.addressJsonValid.checksum, res.getOrNull()?.get(1)?.checksum)
    }

    @Test
    fun should_fetch_address_supplements() = runTest(testDispatcher) {
        // Given
        val address = addressAutoCompleteFixture

        val addressSupplement = addressSupplementFixture.copy(
            checksum = "checksum-test",
            supplements = listOf("Bat A", "Bat B"),
        )
        val addressSupplementJson = AddressSupplementJson(
            longitude = addressSupplement.longitude,
            latitude = addressSupplement.latitude,
            supplements = addressSupplement.supplements,
            checksum = addressSupplement.checksum,
        )
        given(
            geolocationApi.getAddressesSupplements(
                eq(address.country),
                eq(SupplementScope.STORE_LOCATOR.name),
                eq(address.toAddressJson()),
            ),
        ).willReturn(addressSupplementJson)

        // When
        val res = repository.addressSupplements(address, SupplementScope.STORE_LOCATOR)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(addressSupplement, res.getOrNull())
    }

    @Test
    fun should_not_fetch_supplements_for_invalid_address() = runTest(testDispatcher) {
        // Given
        val address = addressAutoCompleteFixture.copy(streetId = "")

        // When
        val res = repository.addressSupplements(address, SupplementScope.STORE_LOCATOR)

        // Then
        assertTrue(res.isFailure)
    }

    @Test
    fun should_search_address() = runTest(testDispatcher) {
        // Given
        val search = "avenue"
        val countryCode = "FRA"
        given(geolocationApi.searchAddresses(eq(search), eq(countryCode)))
            .willReturn(
                listOf(
                    Data.addressJsonManyStreetNumbers,
                    Data.addressJsonIncomplete,
                    Data.addressJsonInvalid2,
                    Data.addressJsonValid,
                ),
            )

        // When
        val res = repository.searchAddress(search, countryCode)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(3, res.getOrNull()?.size)
        assertEquals(Data.addressJsonValid.streetId, res.getOrNull()?.get(1)?.identifier)
    }
}
