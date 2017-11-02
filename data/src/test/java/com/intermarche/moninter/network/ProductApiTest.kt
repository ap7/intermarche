package com.intermarche.moninter.network

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.data.network.product.ProductApi
import com.intermarche.moninter.data.network.product.ProductsSearchResponse
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test

class ProductApiTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ProductApi

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi<ProductApi>()
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_search_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/rechercheproduits/v1/pdvs/pdvId/products/byKeyword") -> {
                    ProductApiTest::class.java.classLoader.getResourceAsStream("search.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        val observer = TestObserver<ProductsSearchResponse>()
        api.search("pdvId", "", 1, 20, 0).subscribe(observer)
        observer.assertValue { (metadata) -> metadata.total == 99 }
        observer.assertValue { value -> value.results.size == 6 }
        observer.assertValue { value ->
            value.results[0] == ProductJson(itm8 = "116",
                                            ean13 = "3571492480009",
                                            productId = "3571492480009",
                                            type = ProductTypeJson("PU", "Pièce Unitaire"),
                                            unitSalesPriceType = UnitSalesPriceTypeJson("P", "€/Kilo"),
                                            pviIncrement = 1,
                                            measureUnit = "g",
                                            weightVolume = 130,
                                            unitRatio = 1000,
                                            minAmount = 1,
                                            maxAmount = 99,
                                            brand = "labeyrie",
                                            label = "Saumon fumé BIO",
                                            packaging = "La barquette de 4 tranches ",
                                            priceOrigin = null,
                                            priceNoVat = 6.00,
                                            vatRate = 5.50,
                                            price = 7.43,
                                            stock = 500,
                                            privateData = "{\"productId\":\"1822\"}",
                                            imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg")
        }
        observer.assertComplete()
    }
}
