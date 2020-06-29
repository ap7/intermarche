package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.EventJson.CartSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.ProductSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.QuantityEventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toJavaArrayList
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Domain {
        val cartEmpty = SynchronizedItems.Empty

        val item1 = ShoppingCart.Item(product = Data().domain.puProduct,
                                      quantityIncrementCount = 1,
                                      acceptsSubstitution = true,
                                      isSynced = false)
        val cartFilled = SynchronizedItems.FilledSynchronizedItems(
                lastSynchronizedDateTime = "2017-08-31T15:00:53+01:00".toDate(),
                items = listOf(item1).toJavaArrayList(),
                totalLoyaltyCardBenefit = 3.00,
                totalDiscount = 2.00,
                acceptsSubstitution = true,
                amount = 7.43,
                animations = emptyList(),
                collectors = emptyList(),
                conflict = mock()
        )


    }

    class Json {

        val responseCart1 by lazy {
            ShoppingCartSynchronizeResponseJson.ShoppingCartJson(
                    lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                     products = listOf(responseCartItem1, responseCartItem2),
                    valorization = ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                                                         totalDiscountStatus = "SUCCESS",
                                                                                                         totalLoyaltyCardBenefit = 1.01,
                                                                                                         totalLoyaltyCardBenefitStatus = "SUCCESS",
                                                                                                         collectors = emptyList()),
                    acceptsSubstitution = null,
                    totalPrice = 349.55,
                    animations = emptyList(),
                    metaData = null,
                    detailPaniers = null)
        }

        val responseCartItem1 by lazy {
            ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ItemJson(
                    ProductJson(
                            productId = "3410280026190",
                            privateData = "{\"nfProductId\": 2302}",
                            ean13 = "3410280026190",
                            type = productType1,
                            unitSalesPriceType = unitSalesPriceType1,
                            pviIncrement = 1,
                            weightVolume = 1000,
                            maxAmount = 99,
                            brand = "Top Budget",
                            label = "Pommes rissolées",
                            packaging = "le sachet de 1 kg",
                            price = 0.79,
                            pricePerUnit = 0.79,
                            strikethroughPrice = 0.0,
                            imageUrls = listOf("http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg"),
                            minWeight = null,
                            stock = 4000,
                            isSubstitutable = true,
                            benefits = emptyList(),
                            isDrive24Compatible = true,
                            universeId = 12,
                            pictograms = listOf(ProductJson.PictogramJson(9443, 6, "", "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg", 1, "produit Bio")),
                            shelveId = 15,
                            familyId = 18,
                            isAvailableInStore = true,
                            isCollectorPartners = false,
                            offers = null,
                            marketPlace = null,
                            catalog = PDV,
                            collectorPoint = 0,
                            lotListProductsJson = null),
                    quantity = 4,
                    acceptsSubstitution = true,
                    price = 3.16,
                    comment = ""
            )
        }

        val responseCartItem2 by lazy {
            ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ItemJson(
                    ProductJson(
                            productId = "3410280026190",
                            privateData = "{\"nfProductId\": 3462}",
                            ean13 = "3256540010864",
                            type = productType2,
                            unitSalesPriceType = unitSalesPriceType2,
                            pviIncrement = 1,
                            weightVolume = 350,
                            maxAmount = 99,
                            brand = "Brioche Pasquier",
                            label = "Pitch - Beignets pomme",
                            packaging = "les 8 beignets de 43,75 g",
                            price = 2.0,
                            pricePerUnit = 2.0,
                            strikethroughPrice = 0.0,
                            imageUrls = listOf("http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/B148ADF4D74D395AE3F3ACF20B05F394.jpg"),
                            minWeight = null,
                            stock = 344,
                            isSubstitutable = true,
                            benefits = emptyList(),
                            isDrive24Compatible = true,
                            universeId = 13,
                            pictograms = listOf(ProductJson.PictogramJson(9443, 6, "", "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg", 1, "produit Bio")),
                            shelveId = 15,
                            familyId = 18,
                            isAvailableInStore = true,
                            isCollectorPartners = false,
                            offers = null,
                            collectorPoint = 0,
                            marketPlace = null,
                            catalog = PDV,
                            lotListProductsJson = null),
                    quantity = 1,
                    acceptsSubstitution = true,
                    price = 2.0,
                    comment = "")
        }

        val requestShoppingCart1 by lazy {
            LastSynchronizedShoppingCartJson(ZonedDateTime.of(2017, 8, 31, 14, 57, 6, 0, ZONE_ID_PARIS), listOf(requestCartItem1))
        }

        val requestCartItem1 by lazy {
            LastSynchronizedShoppingCartJson.ItemJson(
                    ItemJson.ProductJson("3410280026190", null, "{\"nfProductId\": 2302}"),
                    3,
                    acceptsSubstitution = true,
                    comment = ""
            )
        }

        val event1 by lazy {
            QuantityEventJson(productId = "3410280026190",
                              privateData = "{\"nfProductId\": 2302}",
                              modificationDate = "2017-08-31T14:58:30+01:00".toDate(),
                              quantityDiff = 1)
        }
        val event2 by lazy {
            CartSubstitutionEventJson(
                    modificationDate = "2017-08-31T14:58:31+01:00".toDate(),
                    acceptsSubstitution = true
            )
        }
        val event3 by lazy {
            ProductSubstitutionEventJson(productId = "3410280026190",
                                         privateData = "{\"nfProductId\": 2302}",
                                         modificationDate = "2017-08-31T14:58:32+01:00".toDate(),
                                         acceptsSubstitution = true)
        }
        val event4 by lazy {
            QuantityEventJson(productId = "3256540010864",
                              privateData = "{\"nfProductId\": 3462}",
                              modificationDate = "2017-08-31T14:59:30+01:00".toDate(),
                              quantityDiff = 1)
        }

        val productType1 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val unitSalesPriceType1 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
        val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    }
}

internal fun String.toDate(): ZonedDateTime = ZonedDateTime.parse(this)


