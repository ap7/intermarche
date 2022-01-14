package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.INNIT_ADDITIVE_RATING
import com.intermarche.moninter.domain.product.details.INNIT_BIO_KEY
import com.intermarche.moninter.domain.product.details.INNIT_NUTRITION_RATING
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ORIGIN_INFO_KEY
import com.intermarche.moninter.domain.product.details.OriginInfo
import com.intermarche.moninter.domain.product.details.OriginInfosProductType
import com.intermarche.moninter.domain.product.details.PRIVATE_COPY_TAX_ID
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductInfoSection
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductInnitQualification
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutriscoreDetails
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductNutritionSection
import com.intermarche.moninter.domain.product.details.ProductNutritionSectionValue
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.nullIfEmpty

// N.B. Tested in NetworkProductsDetailsRepository

fun ProductDetailsJson.toDomain(scoreLevels: List<ScoreLevel>): ProductDetails {
    val product = toProductJson().toProduct(scoreLevels)
    return ProductDetails(
        informations = extension?.informations?.toDomain(extension.features),
        nutrition = extension?.nutrition?.toDomain(),
        nutriscore = extension?.nutriscore?.toDomain(),
        origin = categories?.origin?.toDomain(),
        product = toProductJson().toProduct(scoreLevels),
        ecoparticipationDeee = categories?.global?.ecoparticipationDeee,
        idTypeStockage = categories?.global?.idTypeStockage,
        productBrandImage = categories?.global?.imageMarque.nullIfEmpty(),
        productInfo = ProductInfo(
            ingredients = categories?.ingredients?.ingredients,
            advantages = categories?.usefulInfo?.advantages,
            origin = categories?.origin?.toDomain(),
            notice = categories?.ingredients?.notice,
            legal = categories?.ingredients?.legal,
            allergens = categories?.ingredients?.allergens?.toAllergens(),
            producer = categories?.ingredients?.producer,
            packaging = categories?.usefulInfo?.packaging
        ),
        nutritionFacts = categories?.nutritionFacts?.toDomain(),
        productHeterogeneous = productsHeterogeneous?.toProducts(scoreLevels = scoreLevels)
            ?: emptyList(),
        alternativesProducts = alternativeProductsJson?.map { it.toDomain(scoreLevels) }
            ?: emptyList(),
        standardProductScoreInnit = productScoreInnitDefaultJson.toDomain(scoreLevels),
        customProductScoreInnit = customProductScoreInnitJson.toDomain(scoreLevels),
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false &&
            FeatureFlippingConfig.isMlAlcoolEnabled(),
        energyClass = energyClass,
        repairIndex = repairIndex.toDomain(),
        privateCopyTax = product.marketPlace?.offers?.firstOrNull {
            it.bestOffer
        }?.privateCopyTax
            ?: extension?.features?.sections?.firstOrNull {
                it.id == PRIVATE_COPY_TAX_ID
            }?.value?.toDoubleOrNull()
    )
}

private fun RepairIndexJson?.toDomain(): String? {
    return this?.value?.toString()?.replace(".", "_")
}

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

private fun AlternativeProductJson.toDomain(scoreLevels: List<ScoreLevel>): Product {
    return productJson.toProduct(scoreLevels, provider, isRecommended = true)
}

private fun ProductNutriscoreJson?.toDomain() = ProductNutriscore(
    id = this?.id,
    label = this?.label,
    details = this?.details?.toDomain()
)

private fun ProductNutritionJson?.toDomain() = ProductNutrition(
    label = this?.label,
    pictoUrl = this?.pictoUrl,
    sections = this?.sections?.map {
        it.toDomain()
    }
)

private fun ProductInformationsJson?.toDomain(features: ProductFeaturesJson?) = ProductInformations(
    label = this?.label,
    pictoUrl = this?.pictoUrl,
    sections = this?.sections?.toDomain(features)
)

// Merge informations with features
private fun List<ProductInfoSectionsJson>.toDomain(features: ProductFeaturesJson?):
    List<ProductInfoSection> {
    val listOfInformations = mutableListOf<ProductInfoSection>()
    listOfInformations.addAll(this.map { it.toDomain() })
    features?.sections?.filter { it.id != PRIVATE_COPY_TAX_ID }.let { list ->
        if (!list.isNullOrEmpty()) {
            listOfInformations.addAll(list.map { it.toDomain() })
        }
    }
    return listOfInformations.toList()
}

private fun toOriginInfo(key: ORIGIN_INFO_KEY, value: String?): OriginInfo? {
    return value?.let {
        OriginInfo(key, value.let { if (value.isBlank()) "-" else value })
    }
}

private fun ProductOriginJson.toDomain(): OriginInfosProductType? {
    return if (this.fishingZone != null) {
        OriginInfosProductType(
            listOfNotNull(
                toOriginInfo(
                    ORIGIN_INFO_KEY.FISHING_ZONE,
                    this.fishingZone
                ),
                toOriginInfo(ORIGIN_INFO_KEY.FISHING_SUB_ZONE, fishingSubZone)
            )
        )
    } else {
        if (this.origin != null) {
            OriginInfosProductType(
                listOfNotNull(
                    toOriginInfo(ORIGIN_INFO_KEY.ORIGIN, this.origin),
                    toOriginInfo(ORIGIN_INFO_KEY.CATEGORY, category),
                    toOriginInfo(ORIGIN_INFO_KEY.VARIETY, variety),
                    toOriginInfo(ORIGIN_INFO_KEY.TREATMENT, treatment),
                    toOriginInfo(ORIGIN_INFO_KEY.CALIBRE, calibre)
                )
            )
        } else {
            if (this.raisedAt != null || this.killedAt != null || this.bornAt != null) {
                OriginInfosProductType(
                    listOfNotNull(
                        toOriginInfo(
                            ORIGIN_INFO_KEY.KILLED_AT,
                            killedAt
                        ),
                        toOriginInfo(ORIGIN_INFO_KEY.BORN_AT, bornAt),
                        toOriginInfo(ORIGIN_INFO_KEY.SPECIE, specie),
                        toOriginInfo(ORIGIN_INFO_KEY.RAISED_AT, raisedAt)
                    )
                )
            } else {
                null
            }
        }
    }
}

fun ProductNutriscoreDetailsJson.toDomain() = ProductNutriscoreDetails(
    referenceUnit = referenceUnit,
    label = label,
    percentage = percentage
)

fun ProductInfoSectionsJson.toDomain() = ProductInfoSection(
    id = id,
    type = type,
    label = label,
    value = value.toString()
)

fun ProductNutritionSectionsJson.toDomain() = ProductNutritionSection(
    type = type,
    label = label,
    groups = groups?.map {
        it.groupValues.map { element ->
            element.toDomain()
        }
    }
)

fun ProductNutritionSectionsValuesJson.toDomain() = ProductNutritionSectionValue(
    label = label,
    value = value?.checkVal()
        ?: "",
    InnitRating = rating?.toInnitNutritionRating()
)

private fun String.toInnitNutritionRating(): INNIT_NUTRITION_RATING? {
    return INNIT_NUTRITION_RATING.values().firstOrNull { it.key == this }
}

private fun String.toAllergens(): List<String> = split(";")

private fun String.checkVal(): String {
    return if (this.isEmpty()) {
        "-"
    } else this
}

fun ProductScoreInnitJson?.toDomain(scoreLevels: List<ScoreLevel>? = emptyList()):
    ProductScoreInnit? {

    return this?.default?.let { score ->
        val qualificationList: MutableList<ProductInnitQualification> = mutableListOf()
        qualificationList.addAll(
            labelsJson?.qualification?.mapNotNull { it.toProductInnitQualification() }
                ?: emptyList()
        )
        qualificationList.addAll(
            labelsJson?.desirables?.mapNotNull { it.toProductInnitQualification() }
                ?.filter { it !in qualificationList }
                ?: emptyList()
        )

        this.scoreInnitRatingJson?.key?.let { key ->
            ProductScoreInnit(
                score = score,
                keyRating = key,
                scoreLevel = scoreLevels?.firstOrNull { it.key == key },
                additives = this.additiveJson?.mapNotNull {
                    it.toDomain()
                } ?: emptyList(),
                avoidables = labelsJson?.avoidables
                    ?.mapNotNull { it.toProductInnitQualification() },
                isBio = qualificationJson?.any { it.key == INNIT_BIO_KEY }
                    ?: false,
                productInnitQualifications = if (qualificationList.isNotEmpty())
                    qualificationList else
                    null,
                ecoScore = ecoScore
            )
        }
    }
}

fun ProductInnitKeyValueJson.toProductInnitQualification(): ProductInnitQualification? {
    return key?.toIntOrNull()?.let {
        ProductInnitQualification(it, displayDetails)
    }
}

fun AdditiveJson.toDomain(): Additive? {

    val label = this.nameJson?.label
    val code = this.nameJson?.code
    val rating = INNIT_ADDITIVE_RATING.values().firstOrNull { it.key == this.levelJson?.key }
    return if (label != null && rating != null) {
        Additive(
            name = if (code == null) label else "$label ($code)",
            rating = rating,
            key = this.nameJson?.key
                ?: ""
        )
    } else {
        null
    }
}
