package com.intermarche.moninter.domain.retailmedia

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.Product
import kotlinx.parcelize.Parcelize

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
    @Deprecated("UsedOnly For FF")
    val impressionTrackers: List<String>?,
    @Deprecated("used only For FF")
    val clickTrackers: List<String>?,
    val template: TemplateRetailMediaFormat,
    val borderColor: String?,
    val callToAction: CallToActionRetailMedia?,
    @Deprecated("used only by old retail media implementation")
    val productsRetailMedia: List<ProductRetailMedia> = emptyList(),
    val auctionId: String? = null,
    // Make field not null after deleting the FF.
    val adTrackingMetaData: AdTrackingMetaData? = null,
)

@Keep
data class ProductRetailMedia(
    val productIds: List<String>,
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
//    @SerializedName("NATIVE_ITM_DIPTYQUE", alternate = arrayOf("NATIVE_ITM_DIPTYQUE_WEB_APP"))
//    DIPTIQUEV1("diptyque"),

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

@Keep
@Parcelize
data class AdTrackingMetaData(
    val auctionId: String,
    val deviceHash: String = "",
    val retailerId: String = "",
    val referer: String = "",
    val impressionToken: String = "",
    val clickToken: String = "",
) : Parcelable
