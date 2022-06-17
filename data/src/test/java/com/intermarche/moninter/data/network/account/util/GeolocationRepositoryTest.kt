package com.intermarche.moninter.data.network.account.util

import com.apptentive.android.sdk.debug.Assert.assertTrue
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun should_fetch_address_autocomplte() = runTest(testDispatcher) {
        // Given
        val search = "avenue"
        val country = Account.Country("FRA", "France métropolitaine")
        given(geolocationApi.getAddressesAutocomplete(eq(search), eq(country.code)))
            .willReturn(
                listOf(
                    Data.addressJsonManyStreetNumbers,
                    Data.addressJsonInvalid,
                    Data.addressJsonInvalid2,
                    Data.addressJsonValid
                )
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
        val address = Data.addressAutoComplete
        val addressSupplementJson = AddressSupplementJson(
            longitude = null,
            latitude = null,
            supplements = listOf("Bat A", "Bat B")
        )
        given(
            geolocationApi.getAddressesSupplements(
                eq(address.streetNumber),
                eq(address.streetId),
                eq(address.country)
            )
        ).willReturn(addressSupplementJson)

        // When
        val res = repository.addressSupplements(address)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf("Bat A", "Bat B"), res.getOrNull())
    }
}
