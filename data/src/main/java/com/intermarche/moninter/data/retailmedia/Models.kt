package com.intermarche.moninter.data.retailmedia

import android.os.Build
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_1_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_2_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_3_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_4_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.SEARCH_KEY
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat

object RetailMediaConst {
    const val CAT_1_KEY = "ID_CAT_LEVEL1"
    const val CAT_2_KEY = "ID_CAT_LEVEL2"
    const val CAT_3_KEY = "ID_CAT_LEVEL3"
    const val CAT_4_KEY = "ID_CAT_LEVEL4"
    const val SEARCH_KEY = "SEARCH"
}

@Keep
data class XanderAdsRequestJson(
    @SerializedName("tags") val tags: List<XanderAdsTagJson>,
    @SerializedName("device") val device: XanderAdsDeviceRequestJson,
)

@Keep
data class XanderAdsDeviceRequestJson(
    @SerializedName("model") val deviceModel: String? = getDeviceModelName(),
    @SerializedName("make") val deviceBrand: String? = getDeviceBrandName(),
    @SerializedName("useragent") val userAgent: String?,
    @SerializedName("device_id") val deviceId: DeviceIdContainer? = null,
    @SerializedName("os") val os: String = "android",
    @SerializedName("limit_ad_tracking") val limitAdTracking: Boolean = false,
    @SerializedName("devtime") val devTime: Long = System.currentTimeMillis(),
)

@Keep
data class DeviceIdContainer(@SerializedName("aaid") val deviceId: String)

fun getDeviceBrandName(): String? {
    return Build.MANUFACTURER
}

fun getDeviceModelName(): String? {
    return Build.MODEL
}

@Keep
data class XanderAdsTagJson(
    @SerializedName("id") val id: Int,
    @SerializedName("keywords") val keywords: List<KeywordJson>,
)

@Keep
data class KeywordJson(
    @SerializedName("key") val key: String,
    @SerializedName("value") val value: List<String>,
)

fun RetailMediaRequest.toXanderAdsTagJson(): XanderAdsTagJson {
    val requests = mutableListOf<KeywordJson>()
    searchKeyword?.let {
        requests.add(KeywordJson(SEARCH_KEY, listOf(it.toSlugify(false))))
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
    return XanderAdsTagJson(
        id = this.placementID,
        keywords = requests,
    )
}

fun List<RetailMediaRequest>.toXanderAdsRequestJson(idfa: String?): XanderAdsRequestJson {
    return XanderAdsRequestJson(
        tags = this.map { it.toXanderAdsTagJson() },
        device = XanderAdsDeviceRequestJson(
            userAgent = this.first().userAgent,
            deviceId = if (idfa.isNullOrBlank()) null else DeviceIdContainer(idfa),
        ),
    )
}

fun RetailMediaRequest.prepareRequest(idfa: String?): XanderAdsRequestJson {
    val requests = mutableListOf<KeywordJson>()
    searchKeyword?.let {
        requests.add(KeywordJson(SEARCH_KEY, listOf(it.toSlugify(false))))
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
                id = this.placementID,
                keywords = requests,
            ),
        ),
        device = XanderAdsDeviceRequestJson(
            userAgent = this.userAgent,
            deviceId = if (idfa.isNullOrBlank()) null else DeviceIdContainer(idfa),
        ),
    )
}

@Keep
data class XanderAdsResponse(@SerializedName("tags") val tags: List<XanderTagResponseJson>?)

@Keep
data class XanderTagResponseJson(
    @SerializedName("auction_id") val auctionId: String?,
    @SerializedName("ads") val ads: List<AdJson>?,
)

@Keep
data class AdJson(@SerializedName("rtb") val rtb: Rtb?) {

    @Keep
    data class Rtb(@SerializedName("native") val native: NativeAd?) {
        @Keep
        data class NativeAd(
            @SerializedName("title") val title: String?,
            @SerializedName("impression_trackers") val impressionTrackers: List<String>?,
            @SerializedName("sponsored") val nativeAdJsonPart1: String?,
            @SerializedName("icon") val brandImage: ImageJson?,
            @SerializedName("main_img") val mainImage: ImageJson?,
            @SerializedName("link") val clickTrackersLinksJson: ClickTrackersJson?,
            @SerializedName("desc2") val nativeAdJsonPart2: String?,
        ) {

            @Keep
            data class ImageJson(@SerializedName("url") val url: String?)
        }
    }
}

@Keep
data class ClickTrackersJson(
    @SerializedName("url") val mainLink: String?,
    @SerializedName("click_trackers") val clicktrakersLinks: List<String>? = emptyList(),
)

@Keep
data class RetailMediaPlacementJson(
    @SerializedName("template") val template: TemplateRetailMediaFormat?,
    @SerializedName("content") val content: RetailMediaContentPlacementJson?,
)

@Keep
data class RetailMediaContentPlacementJson(
    @SerializedName("borderColor") val borderColor: String?,
    @SerializedName("callToAction") val callToAction: CallToActionRetailMediaJson?,
    @SerializedName("products") val productsRetailMedia: List<ProductRetailMediaJson>?,
    @SerializedName("title") val title: String? = null,
)

@Keep
data class ProductRetailMediaJson(

    @SerializedName("productIds") val productIds: List<String>?,
    @SerializedName("callToAction") val callToAction: CallToActionRetailMediaJson?,
)

@Keep
data class CallToActionRetailMediaJson(
    @SerializedName("backgroundColor") val backgroundColor: String?,
    @SerializedName("backgroundHoverColor") val backgroundHoverColor: String?,
    @SerializedName("text") val text: String?,
    @SerializedName("textColor") val textColor: String?,
    @SerializedName("textHoverColor") val textHoverColor: String?,
    @SerializedName("redirectionUrlApp") val redirectionUrl: String?,
    @SerializedName("shopId") val shopId: String?,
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
        shopId = shopId,
    )
}

fun ProductRetailMediaJson.toDomain(): ProductRetailMedia? {
    return productIds?.filter { it.isNotBlank() }?.let {
        if (it.isEmpty()) {
            null
        } else {
            ProductRetailMedia(
                productIds = it,
                callToAction?.toDomain(),
            )
        }
    }
}

@Keep
data class RetailMediaPlacement(
    val template: TemplateRetailMediaFormat,
    val borderColor: String?,
    val callToAction: CallToActionRetailMedia?,
    val productsRetailMedia: List<ProductRetailMedia>,
    val title: String? = null,
)

@Suppress("ReturnCount")
fun RetailMediaPlacementJson.mapToModel(): RetailMediaPlacement? {
    if (template == null || content == null) return null
    val productRetailMediaList = this.content.productsRetailMedia?.mapNotNull { it.toDomain() }
    if (
        productRetailMediaList.isNullOrEmpty() && template == TemplateRetailMediaFormat.DIPTIQUEV1
    ) {
        return null
    }
    return RetailMediaPlacement(
        template = template,
        productsRetailMedia = productRetailMediaList ?: emptyList(),
        borderColor = content.borderColor,
        callToAction = this.content.callToAction?.toDomain(),
        title = if (content.title.isNullOrBlank()) null else content.title,
    )
}
