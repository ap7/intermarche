package com.intermarche.moninter.domain.retailmedia

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.Product

data class Dyptique(
        val retailMediaAd: RetailMediaAd,
        val product: Product,
        val shouldShowShopRedirection: Boolean
)

data class RetailMediaAd(
        val brandImageUrl: String?,
        val bannerImageUrl: String?,
        val impressionTrackers: List<String>?,
        val retailMediaPlacement: RetailMediaPlacement
)

data class RetailMediaPlacement(
        val template: TEMPLATE_RETAIL_MEDIA,
        val borderColor: String?,
        val callToAction: CallToActionRetailMedia?,
        val productsRetailMedia: List<ProductRetailMedia>

)

data class ProductRetailMedia(
        val productIds: List<Long>,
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


enum class TEMPLATE_RETAIL_MEDIA {
    @SerializedName("NATIVE_ITM_DIPTYQUE")
    NATIVE_ITM_DIPTYQUE
}

