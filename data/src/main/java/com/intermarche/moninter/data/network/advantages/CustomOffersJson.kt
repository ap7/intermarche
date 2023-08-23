package com.intermarche.moninter.data.network.advantages

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.CustomOfferDiscount
import com.intermarche.moninter.domain.advantages.CustomOfferProduct
import com.intermarche.moninter.domain.advantages.CustomOfferResponse
import com.intermarche.moninter.domain.advantages.CustomOfferType
import com.intermarche.moninter.domain.advantages.CustomOfferUnit
import com.intermarche.moninter.utils.DateFormatter.helenaDateFormatter
import com.intermarche.moninter.utils.toLocalDateTime

const val CUSTOM_OFFERS_DEFAULT_SIZE = 20L

@Keep
data class CustomOfferRequestJson(
    @SerializedName("page") val page: Long,
    @SerializedName("favorite") val favorite: Boolean = false,
    @SerializedName("size") val size: Long = CUSTOM_OFFERS_DEFAULT_SIZE,
)

@Keep
data class CustomOfferResponseJson(
    @SerializedName("offersTotalNumber") val offersTotalNumber: Long,
    @SerializedName("currentPage") val currentPage: Long,
    @SerializedName("numberOfElements") val numberOfElements: Long,
    @SerializedName("totalPages") val totalPages: Long,
    @SerializedName("offers") val offers: List<CustomOfferJson>,
)

@Keep
data class CustomOfferJson(
    @SerializedName("id") val offerId: String,
    @SerializedName("name") val name: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("outOfStockDate") val maxUsesReachedDate: String?,
    @SerializedName("maxAvailableOffers") val maxAvailableOffers: Long,
    @SerializedName("numberOfRemainingOffers") val numberOfRemainingOffers: Long,
    @SerializedName("discount") val discount: CustomOfferDiscountJson,
    @SerializedName("products") val products: List<CustomOfferProductJson>,
    @SerializedName("image") val image: String,
    @SerializedName("favorite") val favorite: Boolean,
)

@Keep
data class CustomOfferFavJson(
    @SerializedName("id") val offerId: String,
    @SerializedName("endDate") val endDate: String,
)

@Keep
data class CustomOfferDiscountJson(
    @SerializedName("type") val type: String,
    @SerializedName("unit") val unit: String,
    @SerializedName("value") val value: Double,
    @SerializedName("minimumNumberProduct") val minimumNumberProduct: Long,
)

@Keep
data class CustomOfferProductJson(
    @SerializedName("ean") val ean: String,
    @SerializedName("category") val category: String?,
    @SerializedName("brand") val brand: String?,
    @SerializedName("department") val department: String?,
)

fun CustomOfferJson.toDomain(): CustomOffer {
    return CustomOffer(
        offerId,
        name,
        endDate.toLocalDateTime(),
        maxUsesReachedDate?.toLocalDateTime(),
        numberOfRemainingOffers,
        maxAvailableOffers,
        discount.toDomain(),
        products.map { it.toDomain() },
        image,
        favorite,
    )
}

fun CustomOfferResponseJson.toDomain(): CustomOfferResponse {
    return CustomOfferResponse(
        offersTotalNumber,
        currentPage,
        numberOfElements,
        totalPages,
        offers.map { it.toDomain() },
    )
}

fun CustomOfferDiscountJson.toDomain(): CustomOfferDiscount {
    return CustomOfferDiscount(
        CustomOfferType.valueOf(type),
        CustomOfferUnit.valueOf(unit),
        value,
        minimumNumberProduct,
    )
}

fun CustomOfferProductJson.toDomain(): CustomOfferProduct {
    return CustomOfferProduct(ean, category, brand, department)
}

fun CustomOffer.toData(): CustomOfferFavJson {
    return CustomOfferFavJson(
        offerId,
        endDate.format(helenaDateFormatter),
    )
}

fun CustomOfferDiscount.toData(): CustomOfferDiscountJson {
    return CustomOfferDiscountJson(
        type.name,
        unit.name,
        value,
        minimumNumberProduct,
    )
}

fun CustomOfferProduct.toData(): CustomOfferProductJson {
    return CustomOfferProductJson(ean, category, brand, department)
}
