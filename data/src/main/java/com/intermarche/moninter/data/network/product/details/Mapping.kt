package com.intermarche.moninter.data.network.product.details

import android.util.Log
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.Additive
import com.intermarche.moninter.domain.product.details.INNIT_ADDITIVE_RATING
import com.intermarche.moninter.domain.product.details.INNIT_BIO_KEY
import com.intermarche.moninter.domain.product.details.INNIT_NUTRITION_RATING
import com.intermarche.moninter.domain.product.details.NutritionFacts
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductInfo
import com.intermarche.moninter.domain.product.details.ProductInfoSection
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.ALLERGENES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORAMTIONS_ALCOOL
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORAMTIONS_AVANTAGES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_INGREDIENTS
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_LEGALES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_PRATIQUES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATION_FABRICANT
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductInnitQualification
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutriscoreDetails
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductNutritionSection
import com.intermarche.moninter.domain.product.details.ProductNutritionSectionValue
import com.intermarche.moninter.domain.product.details.ProductOrigin
import com.intermarche.moninter.domain.product.details.ProductScoreInnit
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.nullIfEmpty

// N.B. Tested in NetworkProductsDetailsRepository

fun ProductDetailsJson.toDomain(scoreLevels: List<ScoreLevel>) =
        ProductDetails(
                informations = extension?.informations?.toDomain(),
                nutrition = extension?.nutrition?.toDomain(),
                nutriscore = extension?.nutriscore?.toDomain(),
                origin = extension?.origin?.firstOrNull()?.toDomain(),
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
                standardProductScoreInnit = productScoreInnitDefaultJson.toDomain(scoreLevels,featureFlipping = FeatureFlippingConfig.isScoreInnitEnabled()),
                customProductScoreInnit = customProductScoreInnitJson.toDomain(scoreLevels,featureFlipping = FeatureFlippingConfig.isScoreInnitPersoEnabled())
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

private fun AlternativeProductJson.toDomain(scoreLevels: List<ScoreLevel>):Product{
   return productJson.toProduct(scoreLevels,provider,isRecommended = true)


}

private fun ProductNutriscoreJson?.toDomain() = ProductNutriscore(id = this?.id,
                                                                  label = this?.label,
                                                                  details = this?.details?.toDomain())

private fun ProductNutritionJson?.toDomain() = ProductNutrition(label = this?.label,
                                                                pictoUrl = this?.pictoUrl,
                                                                sections = this?.sections?.map {
                                                                    it.toDomain()
                                                                }
)

private fun ProductInformationsJson?.toDomain() = ProductInformations(label = this?.label,
                                                                      pictoUrl = this?.pictoUrl,
                                                                      sections = this?.sections?.map {
                                                                          it.toDomain()
                                                                      }
)

private fun ProductOriginJson.toDomain() = ProductOrigin(origin = origin?.checkOriginEmptyVal(),
                                                         raisedAt = raisedAt?.checkOriginEmptyVal(),
                                                         killedAt = killedAt?.checkOriginEmptyVal(),
                                                         specie = specie?.checkOriginEmptyVal())


private fun String.checkOriginEmptyVal() = if (this.trim() == "-") {
    null
} else this

fun ProductNutriscoreDetailsJson.toDomain() = ProductNutriscoreDetails(referenceUnit = referenceUnit,
                                                                       label = label,
                                                                       percentage = percentage)

fun ProductInfoSectionsJson.toDomain() = ProductInfoSection(id = id.toIdType(),
                                                            type = type,
                                                            label = label,
                                                            value = value
)

fun ProductNutritionSectionsJson.toDomain() = ProductNutritionSection(type = type,
                                                                      label = label,
                                                                      groups = groups?.map {
                                                                          it.groupValues.map { element ->
                                                                              element.toDomain()
                                                                          }
                                                                      })


fun ProductNutritionSectionsValuesJson.toDomain() = ProductNutritionSectionValue(label = label,
                                                                                 value = value?.checkVal()
                                                                                         ?: "",
                                                                                 InnitRating = rating?.toInnitNutritionRating())

private fun String.toInnitNutritionRating(): INNIT_NUTRITION_RATING? {
    return if (FeatureFlippingConfig.isScoreInnitEnabled()) INNIT_NUTRITION_RATING.values().firstOrNull { it.key == this } else null
}

private fun String.toAllergens(): List<String> = split(";")


private fun String.checkVal(): String {
    return if (this.isEmpty()) {
        "-"
    } else this
}

private fun String.toIdType() = when (this) {
    "informations_pratiques" -> INFORMATIONS_PRATIQUES
    "allergenes" -> ALLERGENES
    "informations_fabricant", "informations" -> INFORMATION_FABRICANT
    "informations_ingredients" -> INFORMATIONS_INGREDIENTS
    "informations_legales" -> INFORMATIONS_LEGALES
    "informations_avantages" -> INFORAMTIONS_AVANTAGES
    "taux_alcool", "degre_alcool" -> INFORAMTIONS_ALCOOL
    else -> throw IllegalArgumentException("Product type code not known $this")
}

fun ProductScoreInnitJson?.toDomain(scoreLevels: List<ScoreLevel>?= emptyList(), featureFlipping: Boolean): ProductScoreInnit? {

    return if (!featureFlipping) null
    else
        this?.default?.let { score ->
            val qualificationList: MutableList<ProductInnitQualification> = mutableListOf()
            qualificationList.addAll(labelsJson?.qualification?.mapNotNull { it.toProductInnitQualification() } ?: emptyList())
            qualificationList.addAll(labelsJson?.desirables?.mapNotNull { it.toProductInnitQualification() }?.filter { it !in qualificationList } ?: emptyList())


            this.scoreInnitRatingJson?.key?.let { key ->
                ProductScoreInnit(score = score,
                                  keyRating = key,
                                  scoreLevel = scoreLevels?.firstOrNull{it.key==key},
                                  additives = this.additiveJson?.mapNotNull {
                                      it.toDomain()
                                  } ?: emptyList(),
                                  avoidables = labelsJson?.avoidables?.mapNotNull { it.toProductInnitQualification() },
                                  isBio = qualificationJson?.any { it.key == INNIT_BIO_KEY }
                                          ?: false,
                                  productInnitQualifications = if (qualificationList.isNotEmpty()) qualificationList else null)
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
        Additive(name = if (code == null) label else "$label ($code)", rating = rating, key = this.nameJson?.key ?: "")
    } else {
        null
    }

}

