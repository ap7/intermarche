package com.intermarche.moninter.domain.product.details

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.STANDARD
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.CHAQUE_JOUR
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_HEURES
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Calendar

enum class SCORE_INNIT_TYPE(val typeTag: String) {
    STANDARD("0"), CUSTOM("1")
}

open class BaseScoreInnitObject(open val standardProductScoreInnit: ProductScoreInnit? = null,
                                open val customProductScoreInnit: ProductScoreInnit? = null) {
    fun getScoreInnit(): ProductScoreInnit? {
        return customProductScoreInnit ?: standardProductScoreInnit
    }

    fun getScoreInnitType(): SCORE_INNIT_TYPE {
        return if (customProductScoreInnit != null) SCORE_INNIT_TYPE.CUSTOM else STANDARD
    }
}

@Parcelize
data class ProductDetails(val productInfo: ProductInfo?,
                          val nutritionFacts: NutritionFacts?,
                          val informations: ProductInformations?,
                          val nutrition: ProductNutrition?,
                          val nutriscore: ProductNutriscore?,
                          val origin: OriginInfosProductType?,
                          val product: Product,
                          val ecoparticipationDeee: Double?,
                          val productBrandImage: String?,
                          val idTypeStockage: String?,
                          val productHeterogeneous: List<Product> = emptyList(),
                          val alternativesProducts: List<Product> = emptyList(),
                          override val standardProductScoreInnit: ProductScoreInnit?,
                          override val customProductScoreInnit: ProductScoreInnit? = null,
                          val isPresentAlcoholProduct: Boolean? = false,
                          var isFromZoom: Boolean = false,
                          val repairIndex: String? = null,
                          val energyClass: String? = null) : BaseScoreInnitObject(standardProductScoreInnit, customProductScoreInnit), Parcelable


@Parcelize
data class ProductNutriscore(val id: String?,
                             val label: String?,
                             val details: ProductNutriscoreDetails?) : Parcelable

@Parcelize
data class ProductNutriscoreDetails(val referenceUnit: String,
                                    val percentage: Int,
                                    val label: String) : Parcelable

@Parcelize
data class ProductInfo(val ingredients: String?,
                       val origin: OriginInfosProductType?,
                       val packaging: String?,
                       val advantages: String?,
                       val notice: String?,
                       val producer: String?,
                       val legal: String?,
                       val allergens: List<String>?) : Parcelable

@Parcelize
data class NutritionFacts(val energyKCal: Int?,
                          val energyKJ: Int?,
                          val starch: String?,
                          val sugar: String?,
                          val carbohydrates: String?,
                          val salt: String?,
                          val protein: String?,
                          val fibers: String?,
                          val polyols: String?,
                          val fat: String?) : Parcelable

@Parcelize
data class ProductInformations(val label: String?,
                               val pictoUrl: String?,
                               val sections: List<ProductInfoSection>?) : Parcelable

@Parcelize
data class ProductInfoSection(val id: String,
                              val type: String,
                              val label: String,
                              val value: String) : Parcelable {
    companion object {
        const val ALLERGENE_ID = "allergenes"
    }
}

@Parcelize
data class ProductNutrition(val label: String?,
                            val pictoUrl: String?,
                            val sections: List<ProductNutritionSection>?) : Parcelable

@Parcelize
data class ProductNutritionSection(val type: String,
                                   val label: String,
                                   val groups: List<List<ProductNutritionSectionValue>>?) : Parcelable

@Parcelize
data class ProductNutritionSectionValue(val label: String,
                                        val value: String,
                                        val InnitRating: INNIT_NUTRITION_RATING? = null) : Parcelable

@Parcelize
data class OriginInfo(val originInfoKeys: ORIGIN_INFO_KEY, val value: String) : Parcelable

@Parcelize
class OriginInfosProductType(val infos: List<OriginInfo>) : Parcelable

enum class ORIGIN_INFO_KEY(val isHighlighted: Boolean) {
    FISHING_ZONE(isHighlighted = true),
    FISHING_SUB_ZONE(isHighlighted = false),
    ORIGIN(isHighlighted = true),
    CATEGORY(isHighlighted = false),
    CALIBRE(isHighlighted = false),
    TREATMENT(isHighlighted = false),
    VARIETY(isHighlighted = false),
    KILLED_AT(isHighlighted = true),
    BORN_AT(isHighlighted = false),
    SPECIE(isHighlighted = false),
    RAISED_AT(isHighlighted = false)

}

@Parcelize
data class ProductScoreInnit(val score: Float, val keyRating: String, var scoreLevel: ScoreLevel? = null, val additives: List<Additive> = emptyList(), val isBio: Boolean = false, val avoidables: List<ProductInnitQualification>? = null, val productInnitQualifications: List<ProductInnitQualification>? = null, val ecoScore: String? = null) : Parcelable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProductScoreInnit

        if (score != other.score) return false
        if (keyRating != other.keyRating) return false
        if (scoreLevel != other.scoreLevel) return false
        if (additives != other.additives) return false
        if (isBio != other.isBio) return false

        return true
    }

    override fun hashCode(): Int {
        var result = score.hashCode()
        result = 31 * result + keyRating.hashCode()
        result = 31 * result + (scoreLevel?.hashCode() ?: 0)
        result = 31 * result + additives.hashCode()
        result = 31 * result + isBio.hashCode()
        return result
    }
}

fun ProductScoreInnit.isAvoidableScore(): Boolean {
    return (score < 0f)
}

fun ProductScoreInnit.getEcoScoreSmallImage() = "smallEcoScore$ecoScore.png"
fun ProductScoreInnit.getEcoScoreImage() = "ecoScore$ecoScore.png"

@Parcelize
data class ProductInnitQualification(val key: Int, val details: String?) : Parcelable

@Parcelize
data class Additive(val name: String, val rating: INNIT_ADDITIVE_RATING, val key: String = "") : Parcelable

fun ProductInfo.isNull(): Boolean {
    return origin == null &&
            ingredients == null &&
            packaging == null &&
            advantages == null &&
            notice == null &&
            producer == null &&
            legal == null &&
            allergens == null
}

@Parcelize
data class FlashSale(
        val startCalendar: ZonedDateTime?,
        val endCalendar: ZonedDateTime?,
        val type: TYPE_FLASH_SALE?
) : Parcelable {

    fun isValid(expirationDate: ZonedDateTime?): Boolean {
        val now = ZonedDateTime.now()
        if (expirationDate == null || endCalendar == null || startCalendar == null) return false
        if (now.isAfter(expirationDate)) return false
        return when (type) {
            PLUSIEURS_JOURS -> true
            CHAQUE_JOUR -> endCalendar.isAfter(now) && startCalendar.isAfter(now)
            PLUSIEURS_HEURES -> endCalendar.isAfter(now) && startCalendar.isBefore(now)
            null -> false
        }
    }

}


enum class TYPE_FLASH_SALE {
    PLUSIEURS_JOURS,
    CHAQUE_JOUR,
    PLUSIEURS_HEURES
}

enum class INNIT_NUTRITION_RATING(val key: String) {
    EXCELLENT("excellent"), GOOD("good"), INSIGNIFICANT("insignificant"), OK("ok"), WEAK("weak"), BAD("bad")
}

enum class INNIT_ADDITIVE_RATING(val key: String) {
    SAFE("safe"), LOW("low"), MODERATE("moderate"), HIGH("high")
}

const val INNIT_BIO_KEY = "BIO"
const val BIO_KEY_JSON = 69


fun ProductDetails.hasNoAlimentaryLegalMention(): Boolean {
    return !energyClass.isNullOrBlank() || !repairIndex.isNullOrBlank()
}
