package com.intermarche.moninter.domain.retailmedia

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.Product

sealed class RetailMediaAdFormat(
    open val retailMediaAd: RetailMediaAd,
)

data class DisplayFormat(
    override val retailMediaAd: RetailMediaAd,
) : RetailMediaAdFormat(retailMediaAd)

data class Dyptique(
    override val retailMediaAd: RetailMediaAd,
    val product: Product,
    val shouldShowShopRedirection: Boolean
) : RetailMediaAdFormat(retailMediaAd)

data class Quadriptique(
    override val retailMediaAd: RetailMediaAd,
    val products: List<Product>,
    val shopId: String?,
    val shouldShowShopRedirection: Boolean
) : RetailMediaAdFormat(retailMediaAd)

data class RetailMediaAd(
    val brandImageUrl: String?,
    val bannerImageUrl: String?,
    val impressionTrackers: List<String>?,
    val clickTrackers: List<String>?,
    val template: TEMPLATE_RETAIL_MEDIA,
    val borderColor: String?,
    val callToAction: CallToActionRetailMedia?,
    val productsRetailMedia: List<ProductRetailMedia>,
    val title: String? = null,
    val auctionId: String? = null
)

data class ProductRetailMedia(
    val productIds: List<String>,
    val callToAction: CallToActionRetailMedia?,
)

data class CallToActionRetailMedia(
    val backgroundColor: String?,
    val backgroundHoverColor: String?,
    val text: String,
    val textColor: String?,
    val textHoverColor: String?,
    val redirectionUrl: String?,
    val shopId: String
)

enum class TEMPLATE_RETAIL_MEDIA(val trackingValue: String) {
    @SerializedName("NATIVE_ITM_DIPTYQUE", alternate = arrayOf("NATIVE_ITM_DIPTYQUE_WEB_APP"))
    DIPTIQUE("dyptique"),

    @SerializedName(
        "NATIVE_ITM_TUILE_DISPLAY",
        alternate = arrayOf("NATIVE_ITM_TUILE_DISPLAY_WEB_APP")
    )
    DISPLAY("display"),

    @SerializedName(
        "NATIVE_ITM_QUADRIPTYQUE",
        alternate = arrayOf("NATIVE_ITM_QUADRIPTYQUE_WEB_APP")
    )
    QUADRIPTIQUE("quadryptique")
}
