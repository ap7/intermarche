package com.intermarche.moninter.network

import com.intermarche.moninter.network.product.ProductApi
import com.intermarche.moninter.network.product.ProductJson
import com.intermarche.moninter.network.product.ProductJson.MeasureUnitJson
import com.intermarche.moninter.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.network.product.ProductsSearchResponse
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test

class ProductApiTest {

    private lateinit var mockServer: MockServer
    private lateinit var api: ProductApi

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        api = HttpApiFactory(mockServer.baseUrl).createHttpAPi<ProductApi>()
    }

    @After
    fun after() {
        mockServer.stop()
    }

    @Test
    fun should_parse_search_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/produits/recherche/v0/recherche") -> {
                    ProductApiTest::class.java.classLoader.getResourceAsStream("search.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        val observer = TestObserver<ProductsSearchResponse>()
        api.search("pdvId", "").subscribe(observer)
        observer.assertValue { (metadata) -> metadata.total == 99 }
        observer.assertValue { value -> value.results.size == 5 }
        observer.assertValue { value ->
            value.results[0] == ProductJson(ean13 = "3571492480009",
                                            weightVolume = 130,
                                            brand = "labeyrie",
                                            label = "Saumon fumé BIO",
                                            packaging = "La barquette de 4 tranches ",
                                            priceOrigin = null,
                                            price = 7.43,
                                            unitSalesPriceType = UnitSalesPriceTypeJson("€/Kilo"),
                                            minAmount = 1,
                                            maxAmount = 99,
                                            stock = 500,
                                            unitRatio = 1000,
                                            measureUnit = "g",
                                            type = ProductTypeJson("PU"),
                                            pviIncrement = 1,
                                            imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg")
        }
        observer.assertComplete()
    }
}