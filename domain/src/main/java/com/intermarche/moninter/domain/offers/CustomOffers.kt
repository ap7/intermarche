package com.intermarche.moninter.domain.offers

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime

@Parcelize
data class CustomOfferResponse(
    val offersTotalNumber: Long,
    val offers: List<CustomOffer>
) : Parcelable

@Parcelize
data class CustomOffer(
    val offerId: String,
    val name: String,
    val endDate: ZonedDateTime,
    val numberOfRemainingOffers: Long,
    val discount: CustomOfferDiscount,
    val products: List<CustomOfferProduct>,
    val image: String,
    var favorite: Boolean
) : Parcelable

@Parcelize
data class CustomOfferDiscount(
    val type: CustomOfferType,
    val unit: CustomOfferUnit,
    val value: Double,
    val minimumNumberProduct: Long
) : Parcelable

@Parcelize
data class CustomOfferProduct(
    val ean: String,
    val category: String,
    val brand: String,
    val department: String
) : Parcelable

enum class CustomOfferType {
    IMMEDIATE,
    LOYALTY
}

enum class CustomOfferUnit {
    PERCENTAGE,
    CURRENCY
}
