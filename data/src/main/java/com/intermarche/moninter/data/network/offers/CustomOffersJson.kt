package com.intermarche.moninter.data.network.offers

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.offers.CustomOfferDiscount
import com.intermarche.moninter.domain.offers.CustomOfferProduct
import com.intermarche.moninter.domain.offers.CustomOfferResponse
import com.intermarche.moninter.domain.offers.CustomOfferType
import com.intermarche.moninter.domain.offers.CustomOfferUnit

data class CustomOfferResponseJson(
    @SerializedName("offersTotalNumber") val offersTotalNumber: Long,
    @SerializedName("offers") val offers: List<CustomOfferJson>
)

data class CustomOfferJson(
    @SerializedName("offerId") val offerId: String,
    @SerializedName("name") val name: String,
    @SerializedName("nbDaysRemaining") val nbDaysRemaining: Long,
    @SerializedName("numberOfRemainingOffers") val numberOfRemainingOffers: Long,
    @SerializedName("discount") val discount: CustomOfferDiscountJson,
    @SerializedName("products") val products: List<CustomOfferProductJson>,
    @SerializedName("image") val image: String,
    @SerializedName("favorite") val favorite: Boolean
)

data class CustomOfferDiscountJson(
    @SerializedName("type") val type: String,
    @SerializedName("unit") val unit: String,
    @SerializedName("value") val value: Double,
    @SerializedName("minimumNumberProduct") val minimumNumberProduct: Long
)

data class CustomOfferProductJson(
    @SerializedName("ean") val ean: String,
    @SerializedName("category") val category: String,
    @SerializedName("brand") val brand: String,
    @SerializedName("department") val department: String
)

fun CustomOfferJson.toDomain(): CustomOffer {
    return CustomOffer(
        offerId,
        name,
        nbDaysRemaining,
        numberOfRemainingOffers,
        discount.toDomain(),
        products.map { it.toDomain() },
        image,
        favorite
    )
}

fun CustomOfferResponseJson.toDomain(): CustomOfferResponse {
    return CustomOfferResponse(offersTotalNumber, offers.map { it.toDomain() })
}

fun CustomOfferDiscountJson.toDomain(): CustomOfferDiscount {
    return CustomOfferDiscount(
        CustomOfferType.valueOf(type),
        CustomOfferUnit.valueOf(unit), value, minimumNumberProduct
    )
}

fun CustomOfferProductJson.toDomain(): CustomOfferProduct {
    return CustomOfferProduct(ean, category, brand, department)
}
