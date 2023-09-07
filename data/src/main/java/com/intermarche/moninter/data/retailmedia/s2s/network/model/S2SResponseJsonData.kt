package com.intermarche.moninter.data.retailmedia.s2s.network.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat

@Keep
data class SearchAdsResponseJson(
    @SerializedName("ads")
    val ads: List<S2SAdJson>,
    @SerializedName("adsParam")
    val adsTrackingMetadata: AdsTrackingMetaDataJson,
)

@Keep
data class S2SAdJson(
    @SerializedName("auctionId")
    val auctionId: String?,
    @SerializedName("placementId")
    val placementId: String?,
    @SerializedName("images")
    val images: List<AdImageJson>?,
    @SerializedName("content")
    val content: ContentJson?,
    @SerializedName("template")
    val template: TemplateRetailMediaFormat?,
    @SerializedName("link")
    val link: String?,
    @SerializedName("trackers")
    val trackers: AdTrackersJson?,
)

@Keep
data class AdTrackersJson(
    @SerializedName("click")
    val click: String?,
    @SerializedName("impression")
    val impression: String?,
)

@Keep
data class AdImageJson(
    @SerializedName("type")
    val type: AdImageTypeJson?,
    @SerializedName("url")
    val url: String?,
    @SerializedName("height")
    val height: Int?,
    @SerializedName("width")
    val width: Int?,
) {
    @Keep
    enum class AdImageTypeJson {
        APP,
        APP_BACKGROUND,
        APP_FOREGROUND,
    }
}

@Keep
data class ContentJson(
    @SerializedName("borderColor")
    val borderColor: String?,
    @SerializedName("callToAction")
    val callToAction: CallToActionJson?,
    @SerializedName("products")
    val products: List<ProductJson>?,
)

@Keep
data class CallToActionJson(
    @SerializedName("backgroundColor")
    val backgroundColor: String?,
    @SerializedName("backgroundHoverColor")
    val backgroundHoverColor: String?,
    @SerializedName("redirectionUrlApp")
    val redirectionUrlApp: String?,
    @SerializedName("redirectionUrlWeb")
    val redirectionUrlWeb: String?,
    @SerializedName("shopId")
    val shopId: String?,
    @SerializedName("text")
    val text: String?,
    @SerializedName("textColor")
    val textColor: String?,
    @SerializedName("textHoverColor")
    val textHoverColor: String?,
)

@Keep
data class AdsTrackingMetaDataJson(
    @SerializedName("deviceId")
    val deviceHash: String?,
    @SerializedName("retailerId")
    val retailerId: String?,
    @SerializedName("referer")
    val referer: String?,
)
