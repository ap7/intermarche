package com.intermarche.moninter.data.network.account.util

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
            assertEquals(json.label, domain.label)
            assertEquals(json.postalCode, domain.postalCode)
            assertEquals(json.city, domain.city)
            assertEquals(json.streetNumber, domain.streetNumber)
            assertEquals(json.streetName, domain.streetName)
            assertEquals(json.country, domain.country)
            assertEquals(json.streetId, domain.streetId)
            assertEquals(json.longitude, domain.longitude)
            assertEquals(json.latitude, domain.latitude)
            assertEquals(json.checksum, domain.checksum)
        }
    }

    @Test
    fun should_ignore_badformated_address() {
        // Given
        val json = Data.addressJsonInvalid

        // When
        val domain = json.toAddressAutoComplete()

        // Then
        assertNull(domain)
    }
}
