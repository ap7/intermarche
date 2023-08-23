package com.intermarche.moninter.data.network.product.details

import androidx.annotation.Keep
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.INNIT_BIO_KEY
import com.intermarche.moninter.domain.product.details.InnitAdditiveRating
import com.intermarche.moninter.domain.product.details.InnitNutritionRating
import com.intermarche.moninter.domain.product.details.NutritionFacts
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
import com.intermarche.moninter.domain.product.details.SponsoredShop
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.nullIfEmpty

// N.B. Tested in NetworkProductsDetailsRepository

internal fun ProductDetailsJson.toDomain(scoreLevels: List<ScoreLevel>): ProductDetails {
    val product = toProductJson().toProduct(scoreLevels)
    return ProductDetails(
        informations = extension?.informations?.toDomain(extension.features),
        nutrition = extension?.nutrition?.toDomain(),
        nutriscore = extension?.nutriscore?.toDomain(),
        origin = mapOrigin(),
        product = toProductJson().toProduct(scoreLevels),
        ecoparticipationDeee = categories?.global?.ecoparticipationDeee,
        idTypeStockage = categories?.global?.idTypeStockage,
        productBrandImage = categories?.global?.imageMarque.nullIfEmpty(),
        productInfo = ProductInfo(
            ingredients = categories?.ingredients?.ingredients,
            advantages = categories?.usefulInfo?.advantages,
            notice = categories?.ingredients?.notice,
            legal = categories?.ingredients?.legal,
            allergens = categories?.ingredients?.allergens?.toAllergens(),
            producer = categories?.ingredients?.producer,
            packaging = categories?.usefulInfo?.packaging,
        ),
        nutritionFacts = categories?.nutritionFacts?.toDomain(),
        productHeterogeneous = productsHeterogeneous?.toProducts(scoreLevels = scoreLevels)
            ?: emptyList(),
        alternativesProducts = alternativeProductsJson?.map { it.toDomain(scoreLevels) }
            ?: emptyList(),
        standardProductScoreInnit = productScoreInnitDefaultJson.toDomain(scoreLevels),
        customProductScoreInnit = customProductScoreInnitJson.toDomain(scoreLevels),
        isPresentAlcoholProduct = (isPresentAlcoholProduct ?: false),
        energyClass = energyClass,
        repairIndex = repairIndex.toDomain(),
        shopId = this.retailerBrandJson?.shopId,
        privateCopyTax = product.marketPlace?.offers?.firstOrNull {
            it.bestOffer
        }?.privateCopyTax
            ?: extension?.features?.sections?.firstOrNull {
                it.id == PRIVATE_COPY_TAX_ID
            }?.value?.toDoubleOrNull(),
        sponsoredShop = sponsoredShop?.toDomain(this),
    )
}

internal fun ProductDetailsJson.mapOrigin(): Map<String, String>? {
    val originInfoDto = categories?.origin?.entries ?: return null
    val mutableMap: MutableMap<String, String> = mutableMapOf()

    originInfoDto.forEach {
        val originValue = it.value
        if (originValue != null) mutableMap[it.key] = originValue
    }
    return if (mutableMap.isEmpty()) null else mutableMap.toMap()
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
    carbohydrates = carbohydrates,
)

private fun AlternativeProductJson.toDomain(scoreLevels: List<ScoreLevel>): Product {
    return productJson.toProduct(scoreLevels, provider, isRecommended = true)
}

private fun ProductNutriscoreJson?.toDomain() = ProductNutriscore(
    id = this?.id,
    label = this?.label,
    details = this?.details?.toDomain(),
)

private fun ProductNutritionJson?.toDomain() = ProductNutrition(
    label = this?.label,
    pictoUrl = this?.pictoUrl,
    sections = this?.sections?.map {
        it.toDomain()
    },
)

private fun ProductInformationsJson?.toDomain(features: ProductFeaturesJson?) = ProductInformations(
    label = this?.label,
    pictoUrl = this?.pictoUrl,
    sections = this?.sections?.toDomain(features),
)

// Merge informations with features
private fun List<ProductInfoSectionsJson>.toDomain(features: ProductFeaturesJson?): List<ProductInfoSection> {
    val listOfInformations = mutableListOf<ProductInfoSection>()
    listOfInformations.addAll(this.map { it.toDomain() })
    features?.sections?.filter { it.id != PRIVATE_COPY_TAX_ID }.let { list ->
        if (!list.isNullOrEmpty()) {
            listOfInformations.addAll(list.map { it.toDomain() })
        }
    }
    return listOfInformations.toList()
}

internal fun ProductNutriscoreDetailsJson.toDomain() = ProductNutriscoreDetails(
    referenceUnit = referenceUnit,
    label = label,
    percentage = percentage,
)

internal fun ProductInfoSectionsJson.toDomain() = ProductInfoSection(
    id = id,
    type = type,
    label = label,
    value = value,
)

internal fun ProductNutritionSectionsJson.toDomain() = ProductNutritionSection(
    type = type,
    label = label,
    groups = groups?.map {
        it.groupValues.map { element ->
            element.toDomain()
        }
    },
)

internal fun ProductNutritionSectionsValuesJson.toDomain() = ProductNutritionSectionValue(
    label = label,
    value = value?.checkVal()
        ?: "",
    InnitRating = rating?.toInnitNutritionRating(),
)

private fun String.toInnitNutritionRating(): InnitNutritionRating? {
    return InnitNutritionRating.values().firstOrNull { it.key == this }
}

private fun String.toAllergens(): List<String> = split(";")

private fun String.checkVal(): String {
    return if (this.isEmpty()) {
        "-"
    } else {
        this
    }
}

internal fun ProductScoreInnitJson?.toDomain(scoreLevels: List<ScoreLevel>? = emptyList()): ProductScoreInnit? {
    if (!FeatureFlippingConfig.isGlobalSmartConsoEnabled()) return null
    return this?.default?.let { score ->
        val qualificationList: MutableList<ProductInnitQualification> = mutableListOf()
        qualificationList.addAll(
            labelsJson?.qualification?.mapNotNull { it.toProductInnitQualification() }
                ?: emptyList(),
        )
        qualificationList.addAll(
            labelsJson?.desirables?.mapNotNull { it.toProductInnitQualification() }
                ?.filter { it !in qualificationList }
                ?: emptyList(),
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
                productInnitQualifications = if (qualificationList.isNotEmpty()) {
                    qualificationList
                } else {
                    null
                },
                ecoScore = ecoScore,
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
    val rating = InnitAdditiveRating.values().firstOrNull { it.key == this.levelJson?.key }
    return if (label != null && rating != null) {
        Additive(
            name = if (code == null) label else "$label ($code)",
            rating = rating,
            key = this.nameJson?.key
                ?: "",
        )
    } else {
        null
    }
}

internal fun SponsoredShopJson.toDomain(productDetail: ProductDetailsJson): SponsoredShop? =
    if (this.label.isNullOrBlank() || this.shopId.isNullOrBlank()) {
        ExceptionReporter.defaultReporter.reportException(
            SponsoredShopMalformedDataException(
                message = productDetail.toString(),
            ),
        )
        null
    } else {
        SponsoredShop(label = label, shopId = shopId)
    }

@Keep
internal class SponsoredShopMalformedDataException(override val message: String? = null) :
    IllegalStateException()
