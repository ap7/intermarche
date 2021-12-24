package com.intermarche.moninter.data.network.cart

import android.content.SharedPreferences
import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.network.cart.newcart.CartApi
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.product.search.ProductSearchApiTest
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.given
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.skyscreamer.jsonassert.JSONAssert

@RunWith(MockitoJUnitRunner.Silent::class)
class ShoppingCartApiTest {

    private lateinit var data: Data
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ShoppingCartApi
    private lateinit var apiV2: CartApi

    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Before
    fun before() {
        data = Data()
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi()
        apiV2 = httpApiFactory.createHttpAPi()
        FeatureFlippingLocal.init(mockPrefs)
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_synchronize_response() {
        // Given
        mockServer.setDispatcher { request ->
            dispatchSynchronize(
                request,
                "shopping_cart_synchronize_response.json",
                "12345"
            )
        }
        val observer = TestObserver<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>()
        // When
        api.synchronize(
            "12345",
            emptyList(),
            ShoppingCartSynchronizeRequestJson(shoppingCart = null, events = listOf())
        ).subscribe(observer)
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
        api.synchronize(
            "12345",
            emptyList(),
            ShoppingCartSynchronizeRequestJson(
                dateClient = "2019-07-16T11:56:15.423+02:00",
                shoppingCart = data.json.requestShoppingCart1,
                events = listOf(
                    data.json.event1,
                    data.json.event2,
                    data.json.event3,
                    data.json.event4
                )
            )
        ).subscribe(observer)
        // Then
        val requestBody = request?.body?.readUtf8()
        JSONAssert.assertEquals(
            readStringContentFile("shopping_cart_synchronize_request.json"),
            requestBody,
            true
        )
    }

    @Test
    fun should_parse_409_response_volume_v2() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }
        mockServer.setDispatcher { request ->
            MockResponse().setResponseCode(409)
                .setBody(
                    readStringContentFile(
                        fileName = "shopping_cart_synchronize_response_2_409_volume.json"
                    )
                )
        }

        apiV2.synchronizeCart(
            "123",
            emptyList(),
            Gson().fromJson(
                readStringContentFile("shopping_cart_synchronize_request_2.json"),
                SynchronizeCartRequestJson::class.java
            ),
            "123"
        )
            .test()
            .assertError {
                if (it is ShoppingCartConflictFoundException) {
                    it.synchronizedItems.conflict != null &&
                        it.synchronizedItems.conflict?.maxVolumeExceeded == 60
                } else {
                    false
                }
            }
    }

    @Test
    fun should_parse_409_unavailable_v2() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }
        mockServer.setDispatcher { request ->
            MockResponse().setResponseCode(409)
                .setBody(
                    body = readStringContentFile(
                        fileName = "shopping_cart_synchronize_response_2_409_invalids.json"
                    )
                )
        }

        apiV2.synchronizeCart(
            "123",
            emptyList(),
            Gson().fromJson(
                readStringContentFile("shopping_cart_synchronize_request_2.json"),
                SynchronizeCartRequestJson::class.java
            ),
            "123"
        )
            .test()
            .assertError {
                if (it is ShoppingCartConflictFoundException) {
                    it.synchronizedItems.conflict != null &&
                        it.synchronizedItems.conflict?.unavailableProducts == listOf("12345")
                } else {
                    false
                }
            }
    }

    @Test
    fun should_parse_409_advantages_v2() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }
        mockServer.setDispatcher { request ->
            MockResponse().setResponseCode(409)
                .setBody(
                    body = readStringContentFile(
                        fileName = "shopping_cart_synchronize_response_2_409_invalids.json"
                    )
                )
        }

        apiV2.synchronizeCart(
            "123",
            emptyList(),
            Gson().fromJson(
                readStringContentFile("shopping_cart_synchronize_request_2.json"),
                SynchronizeCartRequestJson::class.java
            ),
            "123"
        )
            .test()
            .assertError {
                if (it is ShoppingCartConflictFoundException) {
                    it.synchronizedItems.conflict != null &&
                        it.synchronizedItems.conflict?.invalidAdvantagesProducts == listOf("12345")
                } else {
                    false
                }
            }
    }

    @Test
    fun should_parse_409_no_stocks_v2() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }
        mockServer.setDispatcher { request ->
            MockResponse().setResponseCode(409)
                .setBody(
                    body = readStringContentFile(
                        fileName = "shopping_cart_synchronize_response_2_409_invalids.json"
                    )
                )
        }

        apiV2.synchronizeCart(
            "123",
            emptyList(),
            Gson().fromJson(
                readStringContentFile("shopping_cart_synchronize_request_2.json"),
                SynchronizeCartRequestJson::class.java
            ),
            "123"
        )
            .test()
            .assertError {
                if (it is ShoppingCartConflictFoundException) {
                    it.synchronizedItems.conflict != null &&
                        it.synchronizedItems.conflict?.noStockProducts == listOf("12345")
                } else {
                    false
                }
            }
    }

    @Test
    fun should_parse_409_partial_stock_v2() {
        given(mockPrefs.getBoolean(FeatureFlippingConfig.getMkpV2Id(), false)).willAnswer { true }
        mockServer.setDispatcher { request ->
            MockResponse().setResponseCode(409)
                .setBody(
                    body = readStringContentFile(
                        fileName = "shopping_cart_synchronize_response_2_409_invalids.json"
                    )
                )
        }

        apiV2.synchronizeCart(
            "123",
            emptyList(),
            Gson().fromJson(
                readStringContentFile("shopping_cart_synchronize_request_2.json"),
                SynchronizeCartRequestJson::class.java
            ),
            "123"
        )
            .test()
            .assertError {
                if (it is ShoppingCartConflictFoundException) {
                    it.synchronizedItems.conflict != null &&
                        it.synchronizedItems.conflict?.stockChanged == listOf("12345")
                } else {
                    false
                }
            }
    }

    @Test
    fun should_dispatch_clear_response() {
        // Given
        mockServer.setDispatcher { request ->
            when {
                request.path?.startsWith("/panier/v3/consommateurs/accountId/panier") ?: false -> {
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
                request.path?.startsWith("/panier/v3/consommateurs/accountId/panier") ?: false -> {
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

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String, storeId: String) =
        createDefaultMockResponse(
            request = request,
            fileName = fileName,
            pathMatcher = "/panier/v3/paniers/$storeId/synchronize"
        )

    private fun readStringContentFile(fileName: String) = ProductSearchApiTest::class.java
        .classLoader?.getResource(fileName)?.readText() ?: ""
}
