package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.product.search.ProductSearchApiTest
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.utils.check
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.skyscreamer.jsonassert.JSONAssert

class ShoppingCartApiTest {

    private lateinit var data: Data
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ShoppingCartApi

    @Before
    fun before() {
        data = Data()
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
    fun should_parse_synchronize_response() {
        // Given
        mockServer.setDispatcher { request -> dispatchSynchronize(request, "shopping_cart_synchronize_response.json", "12345") }
        val observer = TestObserver<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>()
        // When
        api.synchronize("12345", emptyList(), ShoppingCartSynchronizeRequestJson(shoppingCart = null, events = listOf())).subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.check(0) { response ->
            assertEquals(data.json.responseCart1, response)
        }
        observer.assertComplete()
    }

    @Test
    fun should_serialize_synchronize_request_to_json() {
        // Given
        var request: RecordedRequest? = null
        mockServer.setDispatcher { r ->
            request = r
            dispatchSynchronize(r, "shopping_cart_synchronize_response.json", "12345")
        }
        val observer = TestObserver<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>()
        // When
        api.synchronize("12345",
                        emptyList(),
                        ShoppingCartSynchronizeRequestJson(
                                dateClient = "2019-07-16T11:56:15.423+02:00",
                                shoppingCart = data.json.requestShoppingCart1,
                                events = listOf(data.json.event1, data.json.event2, data.json.event3, data.json.event4))).subscribe(observer)
        // Then
        val requestBody = request?.body?.readUtf8()
        JSONAssert.assertEquals(readStringContentFile("shopping_cart_synchronize_request.json"), requestBody, true)
    }

    @Test
    fun should_dispatch_clear_response() {
        // Given
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/panier/v3/consommateurs/accountId/panier") -> {
                    MockResponse().setResponseCode(200)
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        // When
        api.clear("accountId")
                .test()
                // Then
                .assertComplete()
    }

    @Test
    fun should_fail_clear() {
        // Given
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/panier/v3/consommateurs/accountId/panier") -> {
                    MockResponse().setResponseCode(401)
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        // When
        api.clear("accountId")
                .test()
                // Then
                .assertError { it is Exception }
    }

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String, storeId: String) = when {
        request.path.startsWith("/panier/v3/paniers/$storeId/synchronize") -> {
            ProductSearchApiTest::class.java.classLoader?.getResourceAsStream(fileName).use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        else -> MockResponse().setResponseCode(404)
    }

    private fun readStringContentFile(fileName: String) = ProductSearchApiTest::class.java.classLoader?.getResource(fileName)?.readText()

}
