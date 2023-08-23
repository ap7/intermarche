package com.intermarche.moninter.data.network.store.delivery

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse
import com.intermarche.moninter.data.network.store.Data
import com.intermarche.moninter.data.utils.MockServer
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class DeliveryApiTest {

    private val data = Data()
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: DeliveryApi

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi()
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_eligibility_response() = runTest {
        // Given
        mockServer.setDispatcher { request ->
            TestResourceMockResponseParse.createDefaultMockResponse(
                request = request,
                fileName = "delivery_eligibility.json",
                pathMatcher = "delivery/v1/stores/storeId/addresses/eligibility",
            )
        }
        // When
        val result = api.pdvAddressesEligibility(storeId = "storeId", request = anyRequestBody)
        // Then
        assertThat(result).isNotNull()
        assertThat(result.addresses.size).isEqualTo(1)
        assertThat(result.addresses.first())
            .isEqualTo(data.json.deliveryEligibilityJson.addresses.first())
        assertThat(result.addresses.first().isEligible)
            .isEqualTo(data.json.deliveryEligibilityJson.addresses.first().isEligible)
    }
}

private val anyRequestBody = PdvAddressesEligibilityRequestJson(
    addresses = listOf(AddressInfoJson(id = 1, longitude = 0.0, latitude = 1.0)),
)
