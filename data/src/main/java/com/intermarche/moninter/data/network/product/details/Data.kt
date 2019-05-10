package com.intermarche.moninter.data.network.product.details


object Data {

    val productDetailsJson = ProductDetailsJson(

            categorization = ProductCategorizationJson(0, 0, 0, 0),
            nutriscore = ProductNutriscoreJson("0", "pictoUrl", "label", ProductNutriscoreDetailsJson("ref", 5, "label")),
            origin = emptyList(),
            prix = ProductPriceJson(50.0, 50.0, 50.0),
            avantages = emptyList(),
            nutrition = ProductNutritionJson("label", "url", emptyList()),
            informations = ProductInformationsJson("label", "pictoUrl", emptyList()),
            global = ProductGlobalJson("", 2, emptyList(), false, false,
                                       0, false, "", "", emptyList(), "", "", emptyList(),
                                       "", "", false, "", 9, 9, 7, 8, ProductPrecommandeJson("", "", false),
                                       "", false, 9, 6, 7, 6, ProductGlobalTypeJson(false, ""), "")
    )

}
