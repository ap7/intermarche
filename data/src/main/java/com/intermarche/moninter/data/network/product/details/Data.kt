package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.ProductJson

object Data {
    val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }

    val productDetailsJson = ProductDetailsJson(
            categories = ProductCategoriesJson(ProductGlobalJson(ecoparticipationDeee = 3.9, imageMarque = "imageMarqueUrl")),
            extension = ProductDetailsExtensionJson(
                    nutriscore = ProductNutriscoreJson("0", "label",
                                                       ProductNutriscoreDetailsJson("ref", 5, "label")),
                    origin = listOf(ProductOriginJson(" - ", "-", "specie", "espagne")),
                    nutrition = ProductNutritionJson("label", "url", emptyList()),

                    informations = ProductInformationsJson("label", "pictoUrl", emptyList())),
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
            shelveId = 15,
            familyId = 18,
            isAvailableInStore = true,
            isCollectorPartners = false,
            collectorPoint = 0,
            pictograms = emptyList(),
            collectorIcon = "",
            collectorLabel = "",
            productOrigin = "")
}
