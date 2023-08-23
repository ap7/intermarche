package com.intermarche.moninter.data.network.account.util

import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddressType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AddressAutoCompleteMappingTest {

    @Test
    fun should_map_wellformat_address() {
        // Given
        val json = Data.addressJsonValid

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNotNull(domain)
        domain?.let { domain ->
            assertEquals(json.postalCode, domain.postalCode)
            assertEquals(json.city, domain.city)
            assertEquals(json.streetNumber, domain.streetNumber)
            assertEquals(json.streetName, domain.streetName)
            assertEquals(json.country, domain.country)
            assertEquals(json.streetId, domain.streetId)
            assertEquals(json.longitude, domain.longitude)
            assertEquals(json.latitude, domain.latitude)
            assertEquals(json.checksum, domain.checksum)
            assertEquals(json.streetNumberList, domain.streetNumberList)
        }
    }

    @Test
    fun should_map_wellformat_address_with_streetnumbers() {
        // Given
        val json = Data.addressJsonManyStreetNumbers

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNotNull(domain)
        domain?.let { domain ->
            assertEquals(json.postalCode, domain.postalCode)
            assertEquals(json.city, domain.city)
            assertEquals(json.streetNumber, domain.streetNumber)
            assertEquals(json.streetName, domain.streetName)
            assertEquals(json.country, domain.country)
            assertEquals(json.streetId, domain.streetId)
            assertEquals(json.longitude, domain.longitude)
            assertEquals(json.latitude, domain.latitude)
            assertEquals(json.checksum, domain.checksum)
            assertEquals(json.streetNumberList, domain.streetNumberList)
        }
    }

    @Test
    fun should_ignore_badformated_address() {
        // Given
        val json = Data.addressJsonIncomplete

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNull(domain)
    }

    @Test
    fun should_ignore_invalid_street_number() {
        // Given
        val json = Data.addressJsonInvalid2

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNull(domain)
    }

    @Test
    fun should_transform_address_with_only_one_number() {
        // Given
        val json = Data.addressJsonValid.copy(
            streetNumber = "",
            streetNumberList = listOf("1"),
        )

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNotNull(domain)
        domain?.let { domain ->
            assertEquals(json.postalCode, domain.postalCode)
            assertEquals(json.city, domain.city)
            assertEquals("1", domain.streetNumber)
            assertEquals(json.streetName, domain.streetName)
            assertEquals(json.country, domain.country)
            assertEquals(json.streetId, domain.streetId)
            assertEquals(json.longitude, domain.longitude)
            assertEquals(json.latitude, domain.latitude)
            assertEquals(json.checksum, domain.checksum)
            assertEquals(json.streetNumberList, domain.streetNumberList)
        }
    }

    @Test
    fun should_transform_address_with_address_type_municipality() {
        // Given
        val json = Data.addressJsonValid.copy(type = "MUNICIPALITY")

        // When
        val domain = json.toStoreStoreAutoCompleteAddress()

        // Then
        assertNotNull(domain)
        assertEquals(StoreAutoCompleteAddressType.MUNICIPALITY, domain?.type)
    }

    @Test
    fun should_transform_address_with_address_type_street() {
        // Given
        val json = Data.addressJsonValid.copy(type = "STREET")

        // When
        val domain = json.toStoreStoreAutoCompleteAddress()

        // Then
        assertNotNull(domain)
        assertEquals(StoreAutoCompleteAddressType.STREET, domain?.type)
    }

    @Test
    fun should_transform_address_with_address_no_type() {
        // Given
        val json = Data.addressJsonValid.copy(type = null)

        // When
        val domain = json.toStoreStoreAutoCompleteAddress()

        // Then
        assertNotNull(domain)
        assertNull(domain?.type)
    }
}
