package com.intermarche.moninter.domain.store

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.mock
import org.junit.Test

class StoreRulesTest {

    @Test
    fun should_ecommerce_be_available() {
        // Given
        val store = store.copy(eCommerceServices = listOf(mock()))
        // Then
        Truth.assertThat(store.eCommerceIsAvailable()).isTrue()
    }

    @Test
    fun should_not_ecommerce_be_available() {
        // Given
        val store = store.copy(eCommerceServices = emptyList())
        // Then
        Truth.assertThat(store.eCommerceIsAvailable()).isFalse()
    }
}

private val store = Store(id = "storeId",
                          tradeNameLabel = "tradeNameLabel",
                          modelLabel = "modelLabel",
                          contact = Store.Contact("tel", "mail", "fax", "mobile"),
                          address = Store.Address("address", null,
                                                  LatLon(0.0, 0.0),
                                                  "postCode",
                                                  "townLabel",
                                                  "region"),
                          services = listOf(Store.Service("serviceCode", "serviceName")),
                          eCommerceServices = emptyList(),
                          openingDays = emptyList(),
                          distance = 1,
                          exceptionalDates = emptyList())
