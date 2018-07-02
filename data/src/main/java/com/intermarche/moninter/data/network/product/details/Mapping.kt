package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductOrigin

// N.B. Tested in NetworkProductsDetailsRepository

fun ProductDetailsJson.toDomain() = with(categories) {
    ProductDetails(
            productInfo = ProductInfo(
                    ingredients = ingredients?.ingredients,
                    advantages = usefulInfo?.advantages,
                    origin = origin?.toDomain(),
                    notice = ingredients?.notice,
                    legal = ingredients?.legal,
                    allergens = ingredients?.allergens?.toAllergens(),
                    producer = ingredients?.producer,
                    packaging = usefulInfo?.packaging
            ),
            nutritionFacts = nutritionFacts?.toDomain()
    )
}

private fun ProductNutritionFactsJson.toDomain() = NutritionFacts(
        energyKCal = energyKCal,
        sugar = sugar,
        starch = starch,
        salt = salt,
        protein = protein,
        polyols = polyols,
        fibers = fibers,
        fat = fat,
        energyKJ = energyKJ,
        carbohydrates = carbohydrates
)

private fun String.toAllergens(): List<String> = split(";")

private fun ProductOriginJson.toDomain() = ProductOrigin(
        raisedAt = raisedAt,
        origin = origin,
        specie = specie,
        killedAt = killedAt
)
