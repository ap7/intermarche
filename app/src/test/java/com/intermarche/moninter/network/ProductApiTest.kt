package com.intermarche.moninter.network

import com.intermarche.moninter.network.product.Product
import com.intermarche.moninter.network.product.ProductApi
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
                request.path.startsWith("/produits/recherche/v2/recherche") -> {
                    val stream = ProductApiTest::class.java.classLoader.getResourceAsStream("search.json")
                    MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        val observer = TestObserver<ProductsSearchResponse>()
        api.search(0, "").subscribe(observer)
        observer.assertValue { (metadata) -> metadata.total == 99 }
        observer.assertValue { value -> value.results.size == 12 }
        observer.assertValue { value ->
            value.results[0] == Product(ean13 = "3571492480009",
                                        productTypeId = 1,
                                        brandTypeId = 6,
                                        priceUnitTypeId = 3,
                                        measureUnit = 3,
                                        weightVolume = 1,
                                        nomenclatureCode = "40484818",
                                        nomenclatureLabel = "MAQUILLAGE",
                                        commercialLabel = "PRODUITS DE TOILETTE",
                                        articleLabel = "PRODUITS DE TOILETTE",
                                        cashierLabel = "PRODUITS DE TOILETTE",
                                        universe = "to define",
                                        etiquetteBrand = "",
                                        tax = 550,
                                        imageUrl = "Image1.png")
        }
        observer.assertComplete()
    }
}