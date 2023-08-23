package com.intermarche.moninter.domain.retailmedia

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.Product

@Keep
sealed class RetailMediaAdFormat(
    open val retailMediaAd: RetailMediaAd,
)

sealed class SliderRetailMediaAdFormat(
    retailMediaAd: RetailMediaAd,
    open val products: List<Product>,
) : RetailMediaAdFormat(retailMediaAd)

@Keep
data class DisplayFormat(
    override val retailMediaAd: RetailMediaAd,
) : RetailMediaAdFormat(retailMediaAd)

@Keep
data class DiptyqueV1(
    override val retailMediaAd: RetailMediaAd,
    val product: Product,
    val shouldShowShopRedirection: Boolean,
) : RetailMediaAdFormat(retailMediaAd)

@Keep
data class DiptyqueV2(
    override val retailMediaAd: RetailMediaAd,
    override val products: List<Product>,
) : SliderRetailMediaAdFormat(retailMediaAd, products)

@Keep
data class Quadriptique(
    override val retailMediaAd: RetailMediaAd,
    override val products: List<Product>,
    val shopId: String?,
    val shouldShowShopRedirection: Boolean,
) : SliderRetailMediaAdFormat(retailMediaAd, products)

@Keep
data class Marronniers(
    override val retailMediaAd: RetailMediaAd,
    override val products: List<Product>,
) : SliderRetailMediaAdFormat(retailMediaAd, products)

@Keep
data class RetailMediaAd(
    val brandImageUrl: String?,
    val bannerImageUrl: String?,
    val impressionTrackers: List<String>?,
    val clickTrackers: List<String>?,
    val template: TemplateRetailMediaFormat,
    val borderColor: String?,
    val callToAction: CallToActionRetailMedia?,
    val productsRetailMedia: List<ProductRetailMedia>,
    val title: String? = null,
    val auctionId: String? = null,
)

@Keep
data class ProductRetailMedia(
    val productIds: List<String>,
    val callToAction: CallToActionRetailMedia?,
)

@Keep
data class CallToActionRetailMedia(
    val backgroundColor: String?,
    val backgroundHoverColor: String?,
    val text: String,
    val textColor: String?,
    val textHoverColor: String?,
    val redirectionUrl: String?,
    val shopId: String,
)

@Keep
enum class TemplateRetailMediaFormat(val trackingValue: String) {
    @SerializedName("NATIVE_ITM_DIPTYQUE", alternate = arrayOf("NATIVE_ITM_DIPTYQUE_WEB_APP"))
    DIPTIQUEV1("diptyque"),

    @SerializedName(
        "NATIVE_ITM_TUILE_DISPLAY",
        alternate = arrayOf("NATIVE_ITM_TUILE_DISPLAY_WEB_APP"),
    )
    DISPLAY("display"),

    @SerializedName(
        "NATIVE_ITM_QUADRIPTYQUE",
        alternate = arrayOf("NATIVE_ITM_QUADRIPTYQUE_WEB_APP"),
    )
    QUADRIPTIQUE("quadryptique"),

    @SerializedName("NATIVE_ITM_DIPTYQUE_V2")
    DIPTYQUEV2("diptyquev2"),

    @SerializedName("NATIVE_MARRONNIER_WEB_APP")
    MARRONNIERS("marronniers"),
}
