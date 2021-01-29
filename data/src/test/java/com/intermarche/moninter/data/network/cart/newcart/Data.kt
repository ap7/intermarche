package com.intermarche.moninter.data.network.cart.newcart

import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import org.threeten.bp.ZonedDateTime

class Data {

    val json by lazy { Json() }

    class Json {

        val responseCart1 by lazy {
            SynchronizeCartResponseJson.ShoppingCartJsonV2(
                    lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
                    valorization = SynchronizeCartResponseJson.ShoppingCartJsonV2.ValorizationJson(totalDiscount = 2.02,
                                                                                                   totalLoyaltyCardBenefit = 1.01,
                                                                                                   loyaltyStatus = "SUCCESS",
                                                                                                   discountStatus = "SUCCESS",
                                                                                                   collectors = emptyList()),
                    amount = 349.55,
                    animations = emptyList(),
                    metaData = null,
                    numberItems = 2,
                    carts = listOf(CartJson(
                            cartId = "cartId",
                            lotProductsList = emptyList(),
                            animations = emptyList(),
                            valorization = SynchronizeCartResponseJson.ShoppingCartJsonV2.ValorizationJson(totalDiscount = 2.02,
                                                                                                           totalLoyaltyCardBenefit = 1.01,
                                                                                                           loyaltyStatus = "SUCCESS",
                                                                                                           discountStatus = "SUCCESS",
                                                                                                           collectors = emptyList()),
                            products = listOf(responseCartItem1, responseCartItem2),
                            acceptsSubstitution = true,
                            cartType = CartType.PDV,
                            amount = 349.55,
                            numberItems = 2,
                            seller = CartSellerJson(ITM_SELLER_ID, ITM_SELLER_NAME),
                            metaData = null
                    ))

            )
        }

        val responseCartItem1 by lazy {
            SynchronizeCartResponseJson.ShoppingCartJsonV2.ItemJson(
                    product = ProductJson(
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
                    amount = 3.16,
                    comment = "",
                    modificationDate = null
            )
        }

        val responseCartItem2 by lazy {
            SynchronizeCartResponseJson.ShoppingCartJsonV2.ItemJson(
                    product = ProductJson(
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
                    amount = 2.0,
                    comment = "",
                    modificationDate = null)
        }

        val productType1 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val unitSalesPriceType1 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
        val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    }
}

internal fun String.toDate(): ZonedDateTime = ZonedDateTime.parse(this)


