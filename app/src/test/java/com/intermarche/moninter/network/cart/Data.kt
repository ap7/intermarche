package com.intermarche.moninter.network.cart

import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequest
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequest.ShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponse
import com.intermarche.moninter.data.network.product.ProductJson

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Domain {


    }

    class Json {

        val responseCart1 by lazy {
            ShoppingCartSynchronizeResponse.ShoppingCartJson(
                    lastSynchronizedDate = "2017-08-31T15:00:53",
                    products = listOf(responseCartItem1, responseCartItem2)
            )
        }

        val responseCartItem1 by lazy {
            ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson(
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
                            imageUrl = "http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg",
                            itm8 = null,
                            measureUnit = null,
                            minAmount = 0, // FIXME null
                            stock = null,
                            unitRatio = 0, // FIXME null
                            priceNoVat = null
                    ),
                    quantity = 4
            )
        }

        val responseCartItem2 by lazy {
            ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson(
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
                            imageUrl = "http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/B148ADF4D74D395AE3F3ACF20B05F394.jpg",
                            itm8 = null,
                            measureUnit = null,
                            minAmount = 0, // FIXME  null
                            stock = null,
                            unitRatio = 0, // FIXME null
                            priceNoVat = null
                    ),
                    quantity = 1)
        }

        val requestShoppingCart1 by lazy {
            ShoppingCartSynchronizeRequest.ShoppingCartJson("2017-08-31T14:57:06", listOf(requestCartItem1))
        }

        val requestCartItem1 by lazy {
            ShoppingCartSynchronizeRequest.ShoppingCartJson.ItemJson(
                    ItemJson.ProductJson("3410280026190", "{\"nfProductId\": 2302}"),
                    3)
        }

        val event1 by lazy {
            ShoppingCartSynchronizeRequest.EventJson(
                    "3410280026190", "{\"nfProductId\": 2302}", "2017-08-31T14:58:30", 1)
        }
        val event2 by lazy {
            ShoppingCartSynchronizeRequest.EventJson(
                    "3410280026190", "{\"nfProductId\": 2302}", "2017-08-31T14:58:31", -1)
        }
        val event3 by lazy {
            ShoppingCartSynchronizeRequest.EventJson(
                    "3410280026190", "{\"nfProductId\": 2302}", "2017-08-31T14:58:32", 1)
        }
        val event4 by lazy {
            ShoppingCartSynchronizeRequest.EventJson(
                    "3256540010864", "{\"nfProductId\": 3462}", "2017-08-31T14:59:30", 1)
        }

        val productType1 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val unitSalesPriceType1 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
        val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    }
}


