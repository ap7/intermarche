package com.intermarche.moninter.data.network.cart

import android.content.SharedPreferences
import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.product.search.ProductSearchApiTest
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class ShoppingCartApiTest {

    private lateinit var data: Data
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var apiV2: CartApi

    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Before
    fun before() {
        data = Data()
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        apiV2 = httpApiFactory.createHttpAPi()
        FeatureFlippingLocal.init(mockPrefs)
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_409_response_volume_v2() {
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
            "123",
            false,
            null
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
            "123",
            false,
            null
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
            "123",
            false,
            null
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
            "123",
            false,
            null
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
            "123",
            false,
            null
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

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String, storeId: String) =
        createDefaultMockResponse(
            request = request,
            fileName = fileName,
            pathMatcher = "/panier/v3/paniers/$storeId/synchronize"
        )
}

fun readStringContentFile(fileName: String) = ProductSearchApiTest::class.java
    .classLoader?.getResource(fileName)?.readText() ?: ""
