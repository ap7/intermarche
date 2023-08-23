package com.intermarche.moninter.data.mkpsellerpinfo.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfo
import com.intermarche.moninter.domain.mkpsellerinfo.ShippingMkpSellerInfo

@Keep
data class MkpSellerInfoContainerJson(
    @SerializedName("shop") val mkpSellerInfo: MkpSellerInfoJson?,
)

@Keep
data class MkpSellerInfoJson(
    @SerializedName("banner") val banner: String?,
    @SerializedName("shopName") val shopName: String?,
    @SerializedName("grade") val grade: Double?,
    @SerializedName("shipping") val shipping: List<ShippingSellerInfoJson>?,
    @SerializedName("evaluationsCount") val evaluationsCount: Int?,
    @SerializedName("shippingCountry") val shippingCountry: String?,
    @SerializedName("returnPolicy") val returnPolicy: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("offersCount") val offersCount: Int?,
)

@Keep
data class ShippingSellerInfoJson(
    @SerializedName("shippingFreeAmount") val shippingFreeAmount: String?,
    @SerializedName("shippingTypeCode") val shippingTypeCode: String?,
    @SerializedName("shippingTypelabel") val shippingTypelabel: String?,
)

fun ShippingSellerInfoJson.toDomain(): ShippingMkpSellerInfo? {
    if (shippingTypelabel == null || shippingTypeCode == null) return null
    return ShippingMkpSellerInfo(
        code = shippingTypeCode,
        label = shippingTypelabel,
    )
}

fun MkpSellerInfoJson.toDomain(): MkpSellerInfo? {
    if (shopName == null) return null
    return MkpSellerInfo(
        image = banner,
        name = shopName,
        rate = grade,
        evaluationsCount = evaluationsCount,
        shippingCountry = shippingCountry,
        description = if (!description.isNullOrBlank()) description else null,
        returnPolicy = if (!returnPolicy.isNullOrBlank()) returnPolicy else null,
        shippingMkpSellerInfoList = shipping?.mapNotNull { it.toDomain() } ?: emptyList(),
        offersCount = offersCount,
    )
}
