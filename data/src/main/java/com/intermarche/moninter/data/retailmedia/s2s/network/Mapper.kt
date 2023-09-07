package com.intermarche.moninter.data.retailmedia.s2s.network

import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdImageJson.AdImageTypeJson.APP
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdImageJson.AdImageTypeJson.APP_BACKGROUND
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdImageJson.AdImageTypeJson.APP_FOREGROUND
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdsPlacementJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdsQueryJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.AdsTrackingMetaDataJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.CallToActionJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.S2SAdJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.SearchAdsRequestJson
import com.intermarche.moninter.data.retailmedia.s2s.network.model.SearchAdsResponseJson
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.Marronniers
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.DIPTYQUEV2
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.DISPLAY
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.MARRONNIERS
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.QUADRIPTIQUE

private const val MAX_NUMBER_OF_PRODUCTS_IN_DIPTYQUE_V_2 = 6
internal const val MIN_PRODUCT_AVAILABLE_IN_SHOP = 3

fun RetailMediaRequest.toSearchAdsRequestJson(idfa: String): SearchAdsRequestJson {
    return SearchAdsRequestJson(
        placements = listOf(mapToPlacement()),
        ifa = idfa,
        query = mapToQuery(),
    )
}

fun List<RetailMediaRequest>.toSearchAdsRequestJson(idfa: String): SearchAdsRequestJson {
    check(isNotEmpty()) { "List must contains at least a RetailMediaRequest" }
    val placements = this.map {
        it.mapToPlacement()
    }
    return SearchAdsRequestJson(
        placements = placements,
        ifa = idfa,
        query = first().mapToQuery(),
    )
}

internal fun RetailMediaRequest.mapToPlacement() =
    AdsPlacementJson(id = placementID.toString())

internal fun RetailMediaRequest.mapToQuery() = AdsQueryJson(
    keyword = searchKeyword?.trim(),
    universeId = firstCategoryId?.trim(),
    departmentId = secondCategoryId?.trim(),
    familyId = thirdCategoryId?.trim(),
    filterId = filterId?.trim(),
)

fun SearchAdsResponseJson.toDomainQuadriptique(scoreLevels: List<ScoreLevel>): Quadriptique? {
    return this.ads.find { it.template == QUADRIPTIQUE }?.let { adsJson ->
        val retailMediaAd = adsJson.toRetailMedia(adsTrackingMetadata)
        if (retailMediaAd == null || retailMediaAd.brandImageUrl.isNullOrBlank()) {
            null
        } else {
            val products =
                adsJson.content?.products?.toProducts(scoreLevels = scoreLevels) ?: emptyList()
            Quadriptique(
                retailMediaAd = retailMediaAd,
                products = products,
                shopId = retailMediaAd.callToAction?.shopId,
                shouldShowShopRedirection = retailMediaAd.callToAction != null,
            )
        }
    }
}

fun S2SAdJson.toRetailMedia(adsTrackingMetaData: AdsTrackingMetaDataJson): RetailMediaAd? {
    return if (template == null || auctionId == null) {
        null
    } else {
        val brandImageUrl: String? = this.images?.find { it.type == APP_FOREGROUND }?.url
        val bannerImageUrl: String? = (
            this.images?.find { it.type == APP_BACKGROUND }
                ?: this.images?.find { it.type == APP }
            )?.url
        val impressionToken = this.trackers?.impression.orEmpty()
        val clickToken = this.trackers?.click.orEmpty()
        val borderColor: String? = this.content?.borderColor
        val callToAction: CallToActionRetailMedia? =
            this.content?.callToAction?.toCallToActionRetailMedia()
        RetailMediaAd(
            brandImageUrl = brandImageUrl,
            bannerImageUrl = bannerImageUrl,
            impressionTrackers = null,
            clickTrackers = null,
            template = template,
            borderColor = borderColor,
            callToAction = callToAction,
            auctionId = auctionId,
            adTrackingMetaData = mapAdTrackingMetaData(
                adsTrackingMetaDataJson = adsTrackingMetaData,
                impressionToken = impressionToken,
                clickToken = clickToken,
                auctionId = auctionId,
            ),
        )
    }
}

private fun CallToActionJson.toCallToActionRetailMedia(): CallToActionRetailMedia? {
    return if (text.isNullOrBlank() || shopId.isNullOrBlank()) {
        null
    } else {
        CallToActionRetailMedia(
            backgroundColor = backgroundColor,
            backgroundHoverColor = backgroundHoverColor,
            text = text,
            textColor = textColor,
            textHoverColor = textHoverColor,
            redirectionUrl = redirectionUrlApp,
            shopId = shopId,
        )
    }
}

fun SearchAdsResponseJson.toDomainRetailMediaAdFormat(
    scoreLevels: List<ScoreLevel>,
): List<RetailMediaAdFormat> {
    return this.ads.mapNotNull { adsJson ->
        val retailMediaAd = adsJson.toRetailMedia(adsTrackingMetadata)
        when (retailMediaAd?.template) {
            DISPLAY -> {
                mapToDisplay(retailMediaAd = retailMediaAd)
            }

            DIPTYQUEV2 -> {
                adsJson.mapToDiptyqueV2(
                    scoreLevels = scoreLevels,
                    retailMediaAd = retailMediaAd,
                )
            }

            MARRONNIERS -> {
                adsJson.mapToMarronniers(
                    scoreLevels = scoreLevels,
                    retailMediaAd = retailMediaAd,
                )
            }

            QUADRIPTIQUE, null -> {
                null
            }
        }
    }
}

private fun mapToDisplay(retailMediaAd: RetailMediaAd): DisplayFormat? {
    return if (retailMediaAd.bannerImageUrl == null ||
        retailMediaAd.callToAction == null
    ) {
        null
    } else {
        DisplayFormat(retailMediaAd = retailMediaAd)
    }
}

private fun S2SAdJson.mapToDiptyqueV2(
    scoreLevels: List<ScoreLevel>,
    retailMediaAd: RetailMediaAd,
): DiptyqueV2? {
    return if (retailMediaAd.brandImageUrl.isNullOrBlank()) {
        null
    } else {
        val products =
            content?.products?.toProducts(scoreLevels = scoreLevels)
                ?.take(MAX_NUMBER_OF_PRODUCTS_IN_DIPTYQUE_V_2) ?: emptyList()
        if (products.isEmpty()) {
            null
        } else {
            DiptyqueV2(retailMediaAd = retailMediaAd, products = products)
        }
    }
}

private fun S2SAdJson.mapToMarronniers(
    scoreLevels: List<ScoreLevel>,
    retailMediaAd: RetailMediaAd,
): Marronniers? {
    return if (retailMediaAd.brandImageUrl.isNullOrBlank()) {
        null
    } else {
        val products =
            content?.products?.toProducts(scoreLevels = scoreLevels)
                ?.takeUnless {
                    it.size < MIN_PRODUCT_AVAILABLE_IN_SHOP
                } ?: emptyList()
        if (products.isEmpty()) {
            null
        } else {
            Marronniers(retailMediaAd = retailMediaAd, products = products)
        }
    }
}

internal fun mapAdTrackingMetaData(
    adsTrackingMetaDataJson: AdsTrackingMetaDataJson,
    impressionToken: String?,
    clickToken: String?,
    auctionId: String,
): AdTrackingMetaData? {
    val deviceHash = adsTrackingMetaDataJson.deviceHash
    return if (impressionToken.isNullOrBlank() || clickToken.isNullOrBlank() ||
        deviceHash.isNullOrBlank()
    ) {
        null
    } else {
        AdTrackingMetaData(
            deviceHash = deviceHash,
            retailerId = adsTrackingMetaDataJson.retailerId.orEmpty(),
            referer = adsTrackingMetaDataJson.referer.orEmpty(),
            impressionToken = impressionToken,
            clickToken = clickToken,
            auctionId = auctionId,
        )
    }
}
