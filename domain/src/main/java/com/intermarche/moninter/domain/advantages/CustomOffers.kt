package com.intermarche.moninter.domain.advantages

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDateTime

const val FREE_PRODUCT_PERCENTAGE = 100.0

@Parcelize
@Keep
data class CustomOfferResponse(
    val offersTotalNumber: Long,
    val currentPage: Long,
    val numberOfElements: Long,
    val totalPages: Long,
    val offers: List<CustomOffer>,
) : Parcelable

@Parcelize
@Keep
data class CustomOffer(
    val offerId: String,
    val name: String,
    val endDate: LocalDateTime,
    val maxUsesReachedDate: LocalDateTime?,
    val numberOfRemainingOffers: Long,
    val maxAvailableOffers: Long,
    val discount: CustomOfferDiscount,
    val products: List<CustomOfferProduct>,
    val image: String,
    var favorite: Boolean,
) : Parcelable

@Parcelize
@Keep
data class CustomOfferDiscount(
    val type: CustomOfferType,
    val unit: CustomOfferUnit,
    val value: Double,
    val minimumNumberProduct: Long,
) : Parcelable

@Parcelize
@Keep
data class CustomOfferProduct(
    val ean: String,
    val category: String?,
    val brand: String?,
    val department: String?,
) : Parcelable

@Keep
enum class CustomOfferType {
    IMMEDIATE,
    LOYALTY,
}

@Keep
enum class CustomOfferUnit {
    PERCENT,
    CURRENCY,
}

fun CustomOfferDiscount.isFreeBundle() = getFreeBundleQty() > 0.0

fun CustomOfferDiscount.getFreeBundleQty(): Double {
    val qty = if (minimumNumberProduct > 1 && value >= FREE_PRODUCT_PERCENTAGE) {
        value / FREE_PRODUCT_PERCENTAGE
    } else {
        0.0
    }
    return qty
}

fun CustomOfferDiscount.toBenefit(): Benefit {
    return if (minimumNumberProduct == 1L) {
        if (type == CustomOfferType.IMMEDIATE) {
            ImmediateReduction(
                type = unit.toBenefitType(),
                value = value,
                amount = 0.0,
                maxAllowedCount = null,
                expirationDate = null,
            )
        } else {
            LoyaltyCardBenefit(
                type = unit.toBenefitType(),
                value = value,
                amount = 0.0,
                maxAllowedCount = null,
                expirationDate = null,
            )
        }
    } else {
        if (isFreeBundle()) {
            BundleDiscount(
                type = BundleDiscount.Type.UNIT,
                value = null,
                amount = getFreeBundleQty(),
                bundleSize = minimumNumberProduct.toInt(),
                maxAllowedCount = null,
                expirationDate = null,
            )
        } else {
            BundleDiscount(
                type = unit.toBenefitBundleType(),
                value = value,
                amount = 0.0,
                bundleSize = minimumNumberProduct.toInt(),
                maxAllowedCount = null,
                expirationDate = null,
            )
        }
    }
}

fun CustomOfferUnit.toBenefitType(): BenefitType {
    return if (this == CustomOfferUnit.PERCENT) BenefitType.PERCENTAGE else BenefitType.AMOUNT
}

fun CustomOfferUnit.toBenefitBundleType(): BundleDiscount.Type {
    return if (this == CustomOfferUnit.PERCENT) {
        BundleDiscount.Type.PERCENTAGE
    } else {
        BundleDiscount.Type.AMOUNT
    }
}
