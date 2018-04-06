package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.data.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test

class ProductSearchApiTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ProductSearchApi

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi<ProductSearchApi>()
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
                request.path.startsWith("/produits/v2/pdvs/pdvId/products/byKeywordAndCategory") -> {
                    ProductSearchApiTest::class.java.classLoader.getResourceAsStream("product_search.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        val observer = TestObserver<ProductsSearchResponseJson>()
        api.search("pdvId", anyRequestBody).subscribe(observer)
        observer.assertValue { (metadata) -> metadata.totalProductCount == 135 }
        observer.assertValue { value -> value.products.size == 20 }
        observer.assertValue { value ->
            value.products[0] == ProductJson(itm8 = null,
                                             ean13 = "3250391518494",
                                             productId = "3250391518494",
                                             type = ProductTypeJson("PUP", "Pièce avec poids"),
                                             unitSalesPriceType = UnitSalesPriceTypeJson(null, "€/Kg"),
                                             pviIncrement = 1,
                                             measureUnit = null,
                                             weightVolume = 126,
                                             unitRatio = null,
                                             minWeight = null,
                                             maxAmount = 99,
                                             brand = "Bio Planteur des Tropiques",
                                             label = "Dosettes café BIO d'Amérique Centrale",
                                             packaging = "les 18 dosettes de 7 Gr",
                                             price = 1.95,
                                             strikethroughPrice = 0.0,
                                             stock = 999999,
                                             privateData = "{\"nfProductId\":39512}",
                                             imageUrls = listOf(
                                                     "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/produit/zoom/E40EB69A4A04D12619C366068D966ACD.jpg",
                                                     "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/produit/zoom/8E527070109DEF4C54388C4DE1192AB9.jpg"
                                             ),
                                             benefits = emptyList(),
                                             universeId = 12)
        }
        observer.assertComplete()
    }
}

val anyRequestBody = ProductSearchRequestJson(null, null, 0, 0, "PRIX", "CROISSANT", listOf())
