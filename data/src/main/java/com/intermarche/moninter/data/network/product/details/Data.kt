package com.intermarche.moninter.data.network.product.details

object Data {

    val productDetailsJson = ProductDetailsJson(categories = ProductCategoriesJson(
            usefulInfo = ProductUsefulInfoJson(
                    packaging = "En bouteille",
                    advantages = "Tipiak revisite pour vous la cuisine authentique avec sa recette Brandade de Morue Parmentier à l'huile d'olive (5%) et aux fines herbes en format individuel.<br>Une petite spécialité gourmande à déguster en solo.<br>De la morue finement cuisinée avec de l'huile d'olive et de l'ail.<br>Une purée de pommes de terre fondante assaisonnée aux fines herbes."
            ),
            nutritionFacts = ProductNutritionFactsJson(
                    energyKCal = 27,
                    carbohydrates = "3,7g",
                    energyKJ = 5476,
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
                    origin = "Mer"
            ),
            vitaminsAndSalts = mapOf(
                    "acide poiscaillique" to "25g",
                    "urinium" to "18g",
                    "Sel de mer" to "2g"
            ), global = ProductGlobalJson(3.9)), pictograms = emptyList())

}