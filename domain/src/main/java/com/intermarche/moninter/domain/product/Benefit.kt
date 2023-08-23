package com.intermarche.moninter.domain.product

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.details.FlashSale
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime
import kotlin.math.min

interface Benefit : Parcelable {

    val isDiscount: Boolean
        get() = false

    val maxAllowedProductCount: Int?
        get() = null
    val flashSale: FlashSale?
    val expirationDate: ZonedDateTime?
    val startDate: ZonedDateTime?
    val notOutOfDate: Boolean?
}

interface Discount : Benefit {

    override val isDiscount: Boolean
        get() = true

    val unitAmount: Double?
        get() = null

    fun computeDiscount(productCount: Int): Double
}

// Avantage Carte
@Parcelize
@Keep
data class LoyaltyCardBenefit(
    val type: BenefitType,
    val value: Double?,
    val amount: Double,
    private val maxAllowedCount: Int?,
    override val expirationDate: ZonedDateTime?,
    override val flashSale: FlashSale? = null,
    override val startDate: ZonedDateTime? = null,
    override val notOutOfDate: Boolean? = null,
) : Benefit {
    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount
}

// EN CE MOMENT
@Parcelize
@Keep
data class CurrentlyBenefit(
    private val maxAllowedCount: Int?,
    override val expirationDate: ZonedDateTime?,
    override val flashSale: FlashSale? = null,
    override val startDate: ZonedDateTime? = null,
    override val notOutOfDate: Boolean? = null,
) : Benefit {

    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount
}

@Parcelize
@Keep
data class GoodDealBenefit(
    private val maxAllowedCount: Int?,
    override val expirationDate: ZonedDateTime?,
    override val flashSale: FlashSale? = null,
    override val startDate: ZonedDateTime? = null,
    override val notOutOfDate: Boolean? = null,
) : Benefit {

    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount
}

// Réduction Immédiate
@Parcelize
@Keep
data class ImmediateReduction(
    val type: BenefitType,
    val value: Double?,
    val amount: Double,
    private val maxAllowedCount: Int?,
    override val expirationDate: ZonedDateTime?,
    override val flashSale: FlashSale? = null,
    override val startDate: ZonedDateTime? = null,
    override val notOutOfDate: Boolean? = null,
) : Discount {
    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount

    @Transient
    override val unitAmount = amount

    override fun computeDiscount(productCount: Int) = productCount * amount
}

// Lot Virtuel Homogène
@Parcelize
@Keep
data class BundleDiscount(
    val type: Type,
    val value: Double?,
    val amount: Double,
    val bundleSize: Int,
    val maxAllowedCount: Int?,
    override val expirationDate: ZonedDateTime?,
    override val flashSale: FlashSale? = null,
    override val startDate: ZonedDateTime? = null,
    override val notOutOfDate: Boolean? = null,
) : Discount {

    override val maxAllowedProductCount: Int?
        get() = if (maxAllowedCount == null) null else maxAllowedCount * bundleSize

    override fun computeDiscount(productCount: Int): Double {
        val bundleCount = (productCount / bundleSize).toInt()
        return amount * if (maxAllowedCount == null) {
            bundleCount
        } else {
            min(
                bundleCount,
                maxAllowedCount,
            )
        }
    }

    @Keep
    enum class Type { AMOUNT, PERCENTAGE, UNIT }
}

@Keep
enum class BenefitType { AMOUNT, PERCENTAGE }
