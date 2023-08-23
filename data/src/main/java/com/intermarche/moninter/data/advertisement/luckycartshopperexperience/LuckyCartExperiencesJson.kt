package com.intermarche.moninter.data.advertisement.luckycartshopperexperience

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.advertisement.AdvertisementProducts

@Keep
data class LuckyCartExperiencesJson(
    @SerializedName("eventId") var eventId: String? = null,
    @SerializedName("experienceId") var experienceId: String? = null,
    @SerializedName("experienceType") var experienceType: String? = null,
    @SerializedName("expiresAt") var expiresAt: String? = null,
    @SerializedName("generatedAt") var generatedAt: String? = null,
    @SerializedName("operationId") var operationId: String? = null,
    @SerializedName("payload") var payload: PayloadJson? = null,
    @SerializedName("shopperId") var shopperId: String? = null,
    @SerializedName("siteKey") var siteKey: String? = null,
) {
    @Keep
    data class PayloadJson(
        @SerializedName("currentEligibleProductQuantity") var currentEligibleProductQuantity: Int? = null,
        @SerializedName("desktopUrl") var desktopUrl: String? = null,
        @SerializedName("eligibleProductLeft") var eligibleProductLeft: Int? = null,
        @SerializedName("eligibleProducts", alternate = ["eligibleProducts:"])
        var eligibleProducts: List<String>? = null,
        @SerializedName("mobileUrl") var mobileUrl: String? = null,
        @SerializedName("priority") var priority: Double? = null,
        @SerializedName("threshold") var threshold: Int? = null,
        @SerializedName("webmobileUrl") var webmobileUrl: String? = null,
        @SerializedName("color") var color: String? = null,
    )
}

fun List<LuckyCartExperiencesJson>.toDomain(): AdvertisementProducts? {
    return kotlin.runCatching {
        this.maxByOrNull { it.payload?.priority ?: 0.0 }?.let { json ->
            AdvertisementProducts(
                backgroundUrl = json.payload!!.mobileUrl!!,
                backgroundColor = json.payload!!.color!!,
                sourceProductIds = json.payload!!.eligibleProducts!!,
            )
        }
    }.getOrNull()
}
