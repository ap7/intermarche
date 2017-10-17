package com.intermarche.moninter.network.cart

import com.intermarche.moninter.data.remote.product.ProductJson

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Domain {


    }

    class Json {

        /* val responseCart1 by lazy {
             ShoppingCartSynchronizeResponse.ShoppingCartJson(
                     lastSynchronizedDate = "2017-08-31T15:00:53",
                     products = listOf(responseCartItem1, responseCartItem2)
             )
         }

         val responseCartItem1 by lazy {
             ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson(
                     productId = "3410280026190",
                     privateData = "{\"nfProductId\": 2302}",
                     quantity = 4,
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
                     modificationDate = "2017-08-31T11:40:59",
                     itm8 = null,
                     measureUnit = null,
                     minAmount = 0, // FIXME null
                     stock = null,
                     unitRatio = 0, // FIXME null
                     priceNoVat = null
             )
         }*/

        /* val responseCartItem2 by lazy {
             ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson(
                     productId = "3410280026190",
                     privateData = "{\"nfProductId\": 3462}",
                     quantity = 1,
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
                     modificationDate = "2017-08-31T14:59:30",
                     itm8 = null,
                     measureUnit = null,
                     minAmount = 0, // FIXME  null
                     stock = null,
                     unitRatio = 0, // FIXME null
                     priceNoVat = null
             )
         }

         val requestShoppingCart1 by lazy {
             ShoppingCartSynchronizeRequest.ShoppingCartJson("2017-08-31T14:57:06", listOf(requestCartitem1))
         }

         val requestCartitem1 by lazy {
             ShoppingCartSynchronizeRequest.ShoppingCartJson.ItemJson(
                     "3410280026190", "{\"nfProductId\": 2302}", 3
             )
         }

         val event1 by lazy {
             ShoppingCartSynchronizeRequest.EventJson(
                     "3410280026190", "{\"nfProductId\": 2302}", 1, "2017-08-31T14:58:30")
         }
         val event2 by lazy {
             ShoppingCartSynchronizeRequest.EventJson(
                     "3410280026190", "{\"nfProductId\": 2302}", -1, "2017-08-31T14:58:31")
         }
         val event3 by lazy {
             ShoppingCartSynchronizeRequest.EventJson(
                     "3410280026190", "{\"nfProductId\": 2302}", 1, "2017-08-31T14:58:32")
         }
         val event4 by lazy {
             ShoppingCartSynchronizeRequest.EventJson(
                     "3256540010864", "{\"nfProductId\": 3462}", 1, "2017-08-31T14:59:30")
         }*/

        val productType1 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
        val unitSalesPriceType1 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
        val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    }
}


