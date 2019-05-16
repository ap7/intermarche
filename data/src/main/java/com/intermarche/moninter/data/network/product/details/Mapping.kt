package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.PICTOGRAM_CATEGORY_QUALITY
import com.intermarche.moninter.data.network.product.toPictogram
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductOrigin

// N.B. Tested in NetworkProductsDetailsRepository

fun ProductDetailsJson.toDomain() =
        ProductDetails(
                productInfo = ProductInfo(
                        ingredients = categories.ingredients?.ingredients,
                        advantages = categories.usefulInfo?.advantages,
                        origin = categories.origin?.toDomain(),
                        notice = categories.ingredients?.notice,
                        legal = categories.ingredients?.legal,
                        allergens = categories.ingredients?.allergens?.toAllergens(),
                        producer = categories.ingredients?.producer,
                        packaging = categories.usefulInfo?.packaging
                ),
                product = toProductJson().toProduct(),
                nutritionFacts = categories.nutritionFacts?.toDomain(),
                pictograms = pictograms?.map { it.toPictogram() }?.filter { it.idCategory == PICTOGRAM_CATEGORY_QUALITY }
        )


private fun ProductNutritionFactsJson.toDomain() = NutritionFacts(
        energyKCal = energyKCal?.toInt(),
        sugar = sugar,
        starch = starch,
        salt = salt,
        protein = protein,
        polyols = polyols,
        fibers = fibers,
        fat = fat,
        energyKJ = energyKJ?.toInt(),
        carbohydrates = carbohydrates
)

private fun String.toAllergens(): List<String> = split(";")

private fun ProductOriginJson.toDomain() = ProductOrigin(
        raisedAt = raisedAt,
        origin = origin,
        specie = specie,
        killedAt = killedAt
)
