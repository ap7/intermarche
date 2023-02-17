package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.never
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class EditShippingAddressUseCaseTest {
    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var geolocationRepository: GeolocationRepository

    @Mock
    lateinit var userAddressesRepository: UserAddressesRepository

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    lateinit var useCase: EditShippingAddressUseCase

    @Before
    fun setup() {
        useCase = EditShippingAddressUseCase(
            geolocationRepository,
            userAddressesRepository,
            onlinePreferences
        )
    }

    @Test
    fun should_fetch_suggestions() = runTest {
        // Given
        val addressLine = "33 rue du chemin vert 75001 Paris"
        given(geolocationRepository.addressAutoComplete(eq(addressLine), eq(useCase.country)))
            .willReturn(Result.success(listOf(Data.addressAutoComplete)))

        // When
        val res = useCase.addressAutoComplete(addressLine)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf(Data.addressAutoComplete), res.getOrNull())
    }

    @Test
    fun should_throw_error_on_suggestions_unavailable() = runTest {
        // Given
        val addressLine = "33 rue du chemin vert 75001 Paris"
        given(geolocationRepository.addressAutoComplete(eq(addressLine), eq(useCase.country)))
            .willReturn(Result.failure(Exception()))

        // When
        val res = useCase.addressAutoComplete(addressLine)

        // Then
        assertTrue(res.isFailure)
    }

    @Test
    fun should_build_suggestions_list_with_street_numbers() {
        // Given
        val suggestion = Data.addressAutoComplete.copy(
            streetNumber = "",
            streetNumberList = listOf("1", "2", "3")
        )

        // When
        val suggestions = useCase.expandStreetNumbers(suggestion)

        // Then
        assertEquals(3, suggestions.size)
        assertEquals("1", suggestions[0].streetNumber)
        assertEquals("2", suggestions[1].streetNumber)
        assertEquals("3", suggestions[2].streetNumber)

        suggestions.forEach {
            assertEquals(suggestion.streetName, it.streetName)
            assertFalse(it.hasManyStreetNumbers())
        }
    }

    @Test
    fun should_fetch_supplements() = runTest {
        // Given
        val addressAutoComplete = Data.addressAutoComplete
        given(
            geolocationRepository.addressSupplements(
                eq(addressAutoComplete),
                eq(SupplementScope.ACCOUNT)
            )
        )
            .willReturn(Result.success(listOf("BAT A", "BAT B")))

        // When
        val res = useCase.addressSupplements(addressAutoComplete, SupplementScope.ACCOUNT)

        // Then
        assertEquals(listOf("BAT A", "BAT B"), res)
    }

    @Test
    fun should_return_empty_list_on_fetch_supplements_error() = runTest {
        // Given
        val addressAutoComplete = Data.addressAutoComplete
        given(
            geolocationRepository.addressSupplements(
                eq(addressAutoComplete),
                eq(SupplementScope.ACCOUNT)
            )
        )
            .willReturn(Result.failure(Exception()))

        // When
        val res = useCase.addressSupplements(addressAutoComplete, SupplementScope.ACCOUNT)

        // Then
        assertEquals(emptyList<String>(), res)
    }

    @Test
    fun should_not_fetch_supplements_for_invalid_address() = runTest {
        // Given
        val addressAutoComplete = Data.addressAutoComplete.copy(streetId = "")

        // When
        val res = useCase.addressSupplements(addressAutoComplete, SupplementScope.ACCOUNT)

        // Then
        assertEquals(emptyList<String>(), res)
        verify(geolocationRepository, never()).addressSupplements(
            eq(addressAutoComplete),
            eq(SupplementScope.ACCOUNT)
        )
    }

    @Test
    fun should_fetch_cities() = runTest {
        // Given
        val zipcode = "02430"
        val cities = listOf("Gauchy")
        given(userAddressesRepository.getCityNamesForZipcode(eq(zipcode))).willReturn(
            Single.just(cities)
        )

        // When
        val res = useCase.citiesForZipCode(zipcode)

        // Then
        assertEquals(cities, res)
    }

    @Test
    fun should_hide_errors_behind_empty() = runTest {
        // Given
        val zipcode = "02430"
        given(userAddressesRepository.getCityNamesForZipcode(eq(zipcode))).willReturn(
            Single.error(Exception(""))
        )

        // When
        val res = useCase.citiesForZipCode(zipcode)

        // Then
        assertEquals(emptyList<String>(), res)
    }

    @Test
    fun should_map_fields_and_save_address() = runTest {
        // Given
        val userAddress = UserAddress(
            id = 2,
            label = "Principal",
            isMainAddress = true,
            addressInfo = UserAddressInfo(
                floor = Floor.FLOOR_2,
                zipCode = "75001",
                digiCode = "DigiCode",
                hasElevator = true,
                cityName = "Paris",
                adviceForDeliveryMan = "Caution !",
                isFlat = true,
                country = useCase.country,
                mainAddress = "33 rue du chemin vert",
                postBox = "BP 467",
                checksum = "#1234",
            ),
            userInfo = UserInfo(
                firstName = "Marcèle",
                lastName = "Michu",
                mobilePhoneNumber = "0600000000",
                homePhoneNumber = "0100000000"
            )
        )

        given(userAddressesRepository.upsertAddress(eq(userAddress)))
            .willReturn(Completable.complete())

        given(onlinePreferences.getAccount()).willReturn(
            Data.partAccount.copy(
                firstName = "Marcèle",
                lastName = "Michu",
                cellPhone = "0600000000",
                phone = "0100000000"
            )
        )

        // When
        val res = useCase.saveAddress(
            id = 2,
            label = "Principal",
            address = Data.addressAutoComplete.copy(
                streetNumber = "33",
                streetName = "rue du chemin vert",
                postalCode = "75001",
                city = "Paris",
                checksum = "#1234",
            ),
            supplement = "BP 467",
            isFlat = true,
            hasElevator = true,
            floor = Floor.FLOOR_2,
            digiCode = "DigiCode",
            adviceForDeliveryMan = "Caution !",
            isMainAddress = true,
        )

        // Then
        assertTrue(res.isSuccess)
    }

    @Test
    fun should_map_fields_and_save_free_entry_address() = runTest {
        // Given
        val userAddress = UserAddress(
            id = 2,
            label = "Principal",
            isMainAddress = true,
            addressInfo = UserAddressInfo(
                floor = Floor.FLOOR_2,
                zipCode = "75001",
                digiCode = "DigiCode",
                hasElevator = true,
                cityName = "Paris",
                adviceForDeliveryMan = "Caution !",
                isFlat = true,
                country = useCase.country,
                mainAddress = "33 rue du chemin vert",
                postBox = "BP 467",
                checksum = null,
                ignoreValidation = true
            ),
            userInfo = UserInfo(
                firstName = "Marcèle",
                lastName = "Michu",
                mobilePhoneNumber = "0600000000",
                homePhoneNumber = "0100000000"
            )
        )

        given(userAddressesRepository.upsertAddress(eq(userAddress)))
            .willReturn(Completable.complete())

        given(onlinePreferences.getAccount()).willReturn(
            Data.partAccount.copy(
                firstName = "Marcèle",
                lastName = "Michu",
                cellPhone = "0600000000",
                phone = "0100000000"
            )
        )

        // When
        val res = useCase.saveAddress(
            id = 2,
            label = "Principal",
            address = Data.addressAutoComplete.copy(
                streetNumber = "33",
                streetName = "rue du chemin vert",
                postalCode = "75001",
                city = "Paris",
                checksum = "",
                isFreeEntry = true
            ),
            supplement = "BP 467",
            isFlat = true,
            hasElevator = true,
            floor = Floor.FLOOR_2,
            digiCode = "DigiCode",
            adviceForDeliveryMan = "Caution !",
            isMainAddress = true,
        )

        // Then
        assertTrue(res.isSuccess)
    }

    @Test
    fun should_rectify_address_with_suggestion() = runTest {
        // Given
        val invalidAddress = UserAddress(
            id = 2,
            label = "Principal",
            isMainAddress = true,
            addressInfo = UserAddressInfo(
                floor = Floor.FLOOR_2,
                zipCode = "75001",
                digiCode = "DigiCode",
                hasElevator = true,
                cityName = "Paris",
                adviceForDeliveryMan = "Caution !",
                isFlat = true,
                country = useCase.country,
                mainAddress = "33 rue du chemin vert",
                postBox = "BP 467"
            ),
            userInfo = UserInfo(
                firstName = "Marcèle",
                lastName = "Michu",
                mobilePhoneNumber = "0600000000",
                homePhoneNumber = "0100000000"
            )
        )
        val validAddress = Data.addressAutoComplete.copy(
            streetNumber = "33",
            streetName = "rue du chemin vert",
            postalCode = "75001",
            city = "Paris",
            checksum = "#1234",
        )

        val expectedAddress = invalidAddress.copy(
            addressInfo = invalidAddress.addressInfo.copy(
                checksum = "#1234",
                postBox = "Complement",
            )
        )

        given(userAddressesRepository.upsertAddress(eq(expectedAddress)))
            .willReturn(Completable.complete())
        // When

        val res = useCase.rectifyAddress(invalidAddress, validAddress, "Complement")

        // Then
        assertTrue(res.isSuccess)
        assertEquals(
            invalidAddress.copy(
                addressInfo = invalidAddress.addressInfo.copy(
                    checksum = "#1234",
                    postBox = "Complement",
                )
            ),
            res.getOrNull()
        )
    }

    @Test
    fun should_delete_address() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(Data.authProfile)
        given(userAddressesRepository.deleteShippingAddress(eq("accountId"), eq(2)))
            .willReturn(
                Completable.complete()
            )

        // When
        val res = useCase.deleteAddress(2)

        // Then
        assertTrue(res.isSuccess)
    }
}
