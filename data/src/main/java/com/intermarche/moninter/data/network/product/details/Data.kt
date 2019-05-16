package com.intermarche.moninter.data.network.product.details

import android.webkit.WebStorage.Origin


object Data {

    val productDetailsJson = ProductDetailsJson(
            extension = ProductDetailsExtensionJson(
                    nutriscore = ProductNutriscoreJson("0", "label",
                                                       ProductNutriscoreDetailsJson("ref", 5, "label")),
                    origin = listOf(ProductOriginJson(" - ", "-", "specie", "espagne")),
                    nutrition = ProductNutritionJson("label", "url", emptyList()),
                    informations = ProductInformationsJson("label", "pictoUrl", emptyList()))
    )

}
