package com.intermarche.moninter.data.retailmedia

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_1_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_2_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_3_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_4_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.FAMILY_PLACEMENT_ID_DEBUG
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.FAMILY_PLACEMENT_ID_RELEASE
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.SEARCH_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.SEARCH_PLACEMENT_ID_DEBUG
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.SEARCH_PLACEMENT_ID_RELEASE
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaPlacement
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TEMPLATE_RETAIL_MEDIA

object RetailMediaConst {
    const val CAT_1_KEY = "ID_CAT_LEVEL1"
    const val CAT_2_KEY = "ID_CAT_LEVEL2"
    const val CAT_3_KEY = "ID_CAT_LEVEL3"
    const val CAT_4_KEY = "ID_CAT_LEVEL4"
    const val SEARCH_KEY = "SEARCH"
    const val SEARCH_PLACEMENT_ID_RELEASE = 24041609
    const val FAMILY_PLACEMENT_ID_RELEASE = 24041608
    const val SEARCH_PLACEMENT_ID_DEBUG = 23807583
    const val FAMILY_PLACEMENT_ID_DEBUG = 23807582
}

data class XanderAdsRequestJson(@SerializedName("tags") val tags: List<XanderAdsTagJson>)

data class XanderAdsTagJson(
    @SerializedName("id") val id: Int,
    @SerializedName("keywords") val keywords: List<KeywordJson>
)

data class KeywordJson(
    @SerializedName("key") val key: String,
    @SerializedName("value") val value: List<String>
)

fun RetailMediaRequest.prepareRequest(): XanderAdsRequestJson {
    val requests = mutableListOf<KeywordJson>()
    searchKeyword?.let {
        requests.add(KeywordJson(SEARCH_KEY, listOf(it)))
    }
    firstCategoryId?.let {
        requests.add(KeywordJson(CAT_1_KEY, listOf(it)))
    }
    secondCategoryId?.let {
        requests.add(KeywordJson(CAT_2_KEY, listOf(it)))
    }
    thirdCategoryId?.let {
        requests.add(KeywordJson(CAT_3_KEY, listOf(it)))
    }
    filterId?.let {
        requests.add(KeywordJson(CAT_4_KEY, listOf(it)))
    }
    return XanderAdsRequestJson(
        tags = listOf(
            XanderAdsTagJson(
                id = getPlacementID(searchKeyword != null),
                keywords = requests
            )
        )
    )
}

fun getPlacementID(isSearch: Boolean): Int {
    return if (isSearch) {
        if (BuildConfig.DEBUG) SEARCH_PLACEMENT_ID_DEBUG else SEARCH_PLACEMENT_ID_RELEASE
    } else {
        if (BuildConfig.DEBUG) FAMILY_PLACEMENT_ID_DEBUG else FAMILY_PLACEMENT_ID_RELEASE
    }
}

data class XanderAdsResponse(@SerializedName("tags") val tags: List<XanderTagResponseJson>?)

data class XanderTagResponseJson(@SerializedName("ads") val ads: List<AdJson>?)

data class AdJson(@SerializedName("rtb") val rtb: Rtb?) {

    data class Rtb(@SerializedName("native") val native: NativeAd?) {

        data class NativeAd(
            @SerializedName("title") val title: String?,
            @SerializedName("impression_trackers") val impressionTrackers: List<String>?,
            @SerializedName("sponsored") val nativeAdJson: String?,
            @SerializedName("icon") val brandImage: ImageJson?,
            @SerializedName("main_img") val mainImage: ImageJson?,
            @SerializedName("link") val clickTrackersLinksJson: ClickTrackersJson?
        ) {

            data class ImageJson(@SerializedName("url") val url: String?)
        }
    }
}

data class ClickTrackersJson(
    @SerializedName("url") val mainLink: String?,
    @SerializedName("click_trackers") val clicktrakersLinks: List<String>? = emptyList()
)

data class RetailMediaPlacementJson(
    @SerializedName("template") val template: TEMPLATE_RETAIL_MEDIA?,
    @SerializedName("content") val content: RetailMediaContentPlacementJson?,
)

data class RetailMediaContentPlacementJson(
    @SerializedName("borderColor") val borderColor: String?,
    @SerializedName("callToAction") val callToAction: CallToActionRetailMediaJson?,
    @SerializedName("products") val productsRetailMedia: List<ProductRetailMediaJson>?
)

data class ProductRetailMediaJson(

    @SerializedName("productIds") val productIds: List<Long>?,
    @SerializedName("callToAction") val callToAction: CallToActionRetailMediaJson?,
)

data class CallToActionRetailMediaJson(
    @SerializedName("backgroundColor") val backgroundColor: String?,
    @SerializedName("backgroundHoverColor") val backgroundHoverColor: String?,
    @SerializedName("text") val text: String?,
    @SerializedName("textColor") val textColor: String?,
    @SerializedName("textHoverColor") val textHoverColor: String?,
    @SerializedName("redirectionUrlApp") val redirectionUrl: String?,
    @SerializedName("shopId") val shopId: String?
)

fun CallToActionRetailMediaJson.toDomain(): CallToActionRetailMedia? {
    if (text.isNullOrBlank() || shopId.isNullOrBlank()) return null
    return CallToActionRetailMedia(
        backgroundColor = backgroundColor,
        backgroundHoverColor = backgroundHoverColor,
        text = text,
        textColor = textColor,
        textHoverColor = textHoverColor,
        redirectionUrl = redirectionUrl,
        shopId = shopId
    )
}

fun ProductRetailMediaJson.toDomain(): ProductRetailMedia? {
    return productIds?.let {
        if (it.isEmpty()) {
            null
        } else {
            ProductRetailMedia(productIds = it, callToAction?.toDomain())
        }
    }
}

fun RetailMediaPlacementJson.toDomain(): RetailMediaPlacement? {
    if (template == null) return null
    val productRetailMediaList = this.content?.productsRetailMedia?.mapNotNull { it.toDomain() }
    if (productRetailMediaList.isNullOrEmpty()) return null
    return RetailMediaPlacement(
        template = template,
        productsRetailMedia = productRetailMediaList,
        borderColor = content?.borderColor,
        callToAction = this.content?.callToAction?.toDomain()
    )
}
