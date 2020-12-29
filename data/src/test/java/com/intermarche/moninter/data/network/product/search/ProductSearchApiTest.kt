package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.data.network.product.shops.Data
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.product.search.Query
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test

class ProductSearchApiTest {

    private val data = Data()

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ProductSearchApi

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
    fun should_parse_search_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/produits/v2/pdvs/pdvId/products/byKeywordAndCategory") -> {
                    ProductSearchApiTest::class.java.classLoader?.getResourceAsStream("product_search.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        api.search("pdvId", anyRequestBody).test()
                .assertValue { (metadata) -> metadata.totalProductCount == 135 }
                .assertValue { value -> value.products.size == 20 }
                .assertValue { value ->
                    value.products[0] == ProductJson(ean13 = "3250391518494",
                                                     productId = "3250391518494",
                                                     type = ProductTypeJson("PUP", "Pièce avec poids"),
                                                     unitSalesPriceType = UnitSalesPriceTypeJson(null, "€/Kg"),
                                                     pviIncrement = 1,
                                                     weightVolume = 126,
                                                     minWeight = null,
                                                     maxAmount = 99,
                                                     brand = "Bio Planteur des Tropiques",
                                                     label = "Dosettes café BIO d'Amérique Centrale",
                                                     packaging = "les 18 dosettes de 7 Gr",
                                                     price = 1.95,
                                                     pricePerUnit = 15.48,
                                                     strikethroughPrice = 0.0,
                                                     stock = 999999,
                                                     isSubstitutable = true,
                                                     privateData = "{\"nfProductId\":39512}",
                                                     imageUrls = listOf(
                                                             "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/produit/zoom/E40EB69A4A04D12619C366068D966ACD.jpg",
                                                             "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/produit/zoom/8E527070109DEF4C54388C4DE1192AB9.jpg"
                                                     ),
                                                     benefits = emptyList(),
                                                     isDrive24Compatible = true,
                                                     universeId = 12,
                                                     shelveId = 15,
                                                     familyId = 18,
                                                     pictograms = listOf(ProductJson.PictogramJson(9443, 6, "Qualite", "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg", 1, "produit Bio")),
                                                     isAvailableInStore = true,
                                                     isCollectorPartners = false,
                                                     offers = null,
                                                     collectorPoint = 0,
                                                     marketPlace = null,
                                                     catalog = PDV,
                                                     lotListProductsJson = null
                    )
                }.assertComplete()
    }

    @Test
    fun should_parse_usual_products_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/produits/v2/consommateurs/idAccount/produits-favoris") -> {
                    ProductSearchApiTest::class.java.classLoader?.getResourceAsStream("usual_products_response.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        api.usualProducts("idAccount").test()
                .assertValue { products -> products.size == 1 }
                .assertValue { products ->
                    products[0] == ProductJson(
                            ean13 = "3250390564843",
                            productId = "3250390564843",
                            type = ProductTypeJson("PUP", "Pièce avec poids"),
                            unitSalesPriceType = UnitSalesPriceTypeJson(null, "€/Kg"),
                            pviIncrement = 1,
                            weightVolume = 400,
                            minWeight = 400,
                            maxAmount = 3,
                            brand = "Fiorini",
                            label = "Di Pierra - Pizza Royale jambon/champignons/mozzarella",
                            packaging = "la pizza de 400 g",
                            price = 0.8900,
                            pricePerUnit = 2.2300,
                            strikethroughPrice = 1.88,
                            stock = 999999,
                            isSubstitutable = true,
                            privateData = "{\"nfProductId\":19431}",
                            imageUrls = listOf(
                                    "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/produit/zoom/23AB506D93A0137E7A12B129C0FB7FC6.jpg"
                            ),
                            benefits = listOf(ProductJson.BenefitJson("RI",
                                                                      "DEVISE",
                                                                      null,
                                                                      0.99,
                                                                      "1577919599",
                                                                      null,
                                                                      3,
                                                                      startDate = "1451602800")),
                            isDrive24Compatible = true,
                            universeId = 262,
                            shelveId = 15,
                            familyId = 18,
                            pictograms = listOf(ProductJson.PictogramJson(7636, 10, "Type de stockage", "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/9617.png", 1, "A conserver au congélateur")),
                            isAvailableInStore = true,
                            isCollectorPartners = false,
                            offers = null,
                            collectorPoint = 0,
                            marketPlace = null,
                            catalog = PDV,
                            lotListProductsJson = null,
                            isPresentAlcoholProduct = false
                    )

                }
                .assertComplete()
    }

    @Test
    fun should_parse_shops_light_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/produits/v2/pdvs/storeId/boutiques") -> {
                    ProductSearchApiTest::class.java.classLoader?.getResourceAsStream("shops_light_response.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }
        api.shopsLight("storeId").test()
                .assertValue { shopsResponse -> shopsResponse.shops.size == 3 }
                .assertValue { shopsResponse -> shopsResponse.shops[0] == data.json.benefits }
                .assertValue { shopsResponse -> shopsResponse.shops[1] == data.json.newProducts }
                .assertValue { shopsResponse -> shopsResponse.shops[2] == data.json.organic }
                .assertComplete()
    }

    @Test
    fun should_parse_shop_response() {
        mockServer.setDispatcher { request ->
            when {
                request.path.startsWith("/produits/v2/pdvs/storeId/boutiques/PROMOTIONS") -> {
                    ProductSearchApiTest::class.java.classLoader?.getResourceAsStream("shop_response.json").use { stream ->
                        MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
                    }
                }
                else -> MockResponse().setResponseCode(404)
            }
        }

        api.shop("storeId", shopId = "PROMOTIONS", body = Query().toJson()).test()
                .assertValue { shopResponse -> shopResponse.shopId == "PROMOTIONS" }
                .assertValue { shopResponse -> shopResponse.title == "PROMOTIONS" }
                .assertValue { shopResponse -> shopResponse.categories.size == 5 }
                .assertValue { shopResponse -> shopResponse.categories == data.json.categories }
                .assertValue { shopResponse -> shopResponse.defaultCategoryProducts[0] == data.json.product }
                .assertComplete()

    }
}

val anyRequestBody = ProductSearchRequestJson(null, null, 0, 0, "PRIX", "CROISSANT", listOf(), emptyList())
