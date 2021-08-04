package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.ProductJson

object Data {
    val unitSalesPriceType2 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }
    val productType2 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }

    val productCategoriesJson = ProductCategoriesJson(ProductGlobalJson(ecoparticipationDeee = 3.9, imageMarque = "imageMarqueUrl"),
            usefulInfo = ProductUsefulInfoJson(
                    packaging = "En bouteille",
                    advantages = "Tipiak revisite pour vous la cuisine authentique avec sa recette Brandade de Morue Parmentier à l'huile d'olive (5%) et aux fines herbes en format individuel.<br>Une petite spécialité gourmande à déguster en solo.<br>De la morue finement cuisinée avec de l'huile d'olive et de l'ail.<br>Une purée de pommes de terre fondante assaisonnée aux fines herbes."
            ),
            nutritionFacts = ProductNutritionFactsJson(
                    energyKCal = 27.0,
                    carbohydrates = "3,7g",
                    energyKJ = 5476.0,
                    fat = "7,5g",
                    fibers = "0,7g",
                    polyols = "27g",
                    protein = "33g",
                    salt = "12g",
                    starch = "35g",
                    sugar = "10g"
            ),
            ingredients = ProductIngredientsJson(
                    producer = "Tipiak",
                    ingredients = "Y'en a beaucoup <br> et c'est du texte en <b>HTML</b> en plus.",
                    allergens = "poisson;lait;œuf",
                    legal = "Ce produit est élaboré à base de poisson, il pourrait donc contenir des arêtes.",
                    notice = "Sortez la barquette de l'étui, et pensez bien à ne pas manger le plastique avec, parce que c'est pas bon le plastique."
            ),
            origin = ProductOriginJson(
                    raisedAt = "Melun",
                    killedAt = "Fleury Merogis",
                    specie = "Sauvage",
                    bornAt = "France"
            ),
            vitaminsAndSalts = mapOf(
                    "acide poiscaillique" to "25g",
                    "urinium" to "18g",
                    "Sel de mer" to "2g"
            ))
    val productExtensionJson = ProductDetailsExtensionJson(
            nutriscore = ProductNutriscoreJson("0", "label",
                    ProductNutriscoreDetailsJson("ref", 5, "label")),
            origin = listOf(ProductOriginJson(" - ", "-", "specie", "espagne")),
            nutrition = ProductNutritionJson("label", "url", emptyList()),

            informations = ProductInformationsJson("label", "pictoUrl", emptyList()), features = null)
    val productDetailsJson = ProductDetailsJson(
            categories = ProductCategoriesJson(ProductGlobalJson(ecoparticipationDeee = 3.9, imageMarque = "imageMarqueUrl"),
                                               usefulInfo = ProductUsefulInfoJson(
                                                       packaging = "En bouteille",
                                                       advantages = "Tipiak revisite pour vous la cuisine authentique avec sa recette Brandade de Morue Parmentier à l'huile d'olive (5%) et aux fines herbes en format individuel.<br>Une petite spécialité gourmande à déguster en solo.<br>De la morue finement cuisinée avec de l'huile d'olive et de l'ail.<br>Une purée de pommes de terre fondante assaisonnée aux fines herbes."
                                               ),
                                               nutritionFacts = ProductNutritionFactsJson(
                                                       energyKCal = 27.0,
                                                       carbohydrates = "3,7g",
                                                       energyKJ = 5476.0,
                                                       fat = "7,5g",
                                                       fibers = "0,7g",
                                                       polyols = "27g",
                                                       protein = "33g",
                                                       salt = "12g",
                                                       starch = "35g",
                                                       sugar = "10g"
                                               ),
                                               ingredients = ProductIngredientsJson(
                                                       producer = "Tipiak",
                                                       ingredients = "Y'en a beaucoup <br> et c'est du texte en <b>HTML</b> en plus.",
                                                       allergens = "poisson;lait;œuf",
                                                       legal = "Ce produit est élaboré à base de poisson, il pourrait donc contenir des arêtes.",
                                                       notice = "Sortez la barquette de l'étui, et pensez bien à ne pas manger le plastique avec, parce que c'est pas bon le plastique."
                                               ),
                                               origin = ProductOriginJson(
                                                       raisedAt = "Melun",
                                                       killedAt = "Fleury Merogis",
                                                       specie = "Sauvage",
                                                       bornAt = "France"
                                               ),
                                               vitaminsAndSalts = mapOf(
                                                       "acide poiscaillique" to "25g",
                                                       "urinium" to "18g",
                                                       "Sel de mer" to "2g"
                                               )),
            extension = productExtensionJson,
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
            productOrigin = "",
            marketPlace = null)
}
