package com.intermarche.moninter.data.retailmedia

import com.google.gson.Gson
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaRepository
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber

class RetailMediaRepositoryImp(
    private val xanderApi: XanderApi,
    private val gson: Gson,
    private val okHttpClient: OkHttpClient,
    private val uniqueIdGenerator: UniqueIdGenerator
) : RetailMediaRepository {
    companion object {
        const val TAG_SRC_DEBUG = "11442321"
        const val TAG_SRC_RELEASE = "11439000"
        const val SEPARATOR_TAG = "|"
    }

    override fun fetchAds(request: RetailMediaRequest): Single<Optional<RetailMediaAd>> {
        return uniqueIdGenerator.getAdvertisingId().onErrorReturn { "" }.map {
            request.prepareRequest(it)
        }.flatMap {
            xanderApi.fetchAdds(it, request.userAgent ?: "")
        }.map { xanderAdsResponse ->
            val tag = xanderAdsResponse.tags?.firstOrNull()
            val auctionId = tag?.auctionId
            val ads = tag?.ads?.firstOrNull()?.rtb?.native
            ads?.nativeAdJson?.let { nativeAdJson ->
                if (nativeAdJson.isBlank()) {
                    null
                } else {
                    val clickTrackerLinks = mutableListOf<String>()
                    ads.clickTrackersLinksJson?.mainLink?.let {
                        if (it.isNotBlank()) clickTrackerLinks.add(it)
                    }
                    ads.clickTrackersLinksJson?.clicktrakersLinks?.filter { it.isNotBlank() }
                        ?.forEach {
                            clickTrackerLinks.add(it)
                        }
                    gson.fromJson(nativeAdJson, RetailMediaPlacementJson::class.java)
                        .mapToModel()
                        ?.let { retailMediaPlacement ->
                            RetailMediaAd(
                                auctionId = auctionId,
                                brandImageUrl = ads.brandImage?.url,
                                bannerImageUrl = ads.mainImage?.url,
                                callToAction = retailMediaPlacement.callToAction,
                                borderColor = retailMediaPlacement.borderColor,
                                title = retailMediaPlacement.title,
                                productsRetailMedia = retailMediaPlacement.productsRetailMedia,
                                template = retailMediaPlacement.template,
                                impressionTrackers = ads.impressionTrackers,
                                clickTrackers =
                                if (clickTrackerLinks.isEmpty())
                                    null else
                                    clickTrackerLinks.toList(),
                            )
                        }
                }
            }
        }
            .map {
                Optional(it)
            }
            .onErrorReturn {
                Timber.e(it)
                empty()
            }
    }

    @Suppress("MaxLineLength")
    override fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<ShoppingCart.Item>,
        userAdId: String
    ): Completable {
        val request = Request.Builder().url(
            "https://ad.doubleclick.net/ddm/activity/src=${if (isDebug) TAG_SRC_DEBUG else TAG_SRC_RELEASE};type=consu0;cat=itmap0;qty=1;cost=$orderAmount;u1=${
            items.joinToString(
                SEPARATOR_TAG
            ) { it.product.idProduit }
            };u2=${
            items.map { it.quantityIncrementCount }.joinToString(SEPARATOR_TAG)
            };u3=${items.joinToString(SEPARATOR_TAG) { it.product.price.toString() }};u4=${
            items.map { it.product.brand }.joinToString(SEPARATOR_TAG)
            };u5=${
            items.joinToString(SEPARATOR_TAG) { it.product.label }
            };u6=${
            items.map { it.price }.joinToString(SEPARATOR_TAG)
            };u7=${
            items.map { it.quantityIncrementCount }.joinToString(SEPARATOR_TAG)
            };dc_lat=0;dc_rdid=$userAdId;tag_for_child_directed_treatment=0;tfua=;npa=;gdpr=;gdpr_consent=;ord=$orderId"
        ).build()
        return Completable.fromCallable {
            okHttpClient.newCall(request).execute()
        }
    }

    override fun sendUrlTag(url: String, userAdId: String): Completable {
        return Completable.fromCallable {
            val request = Request.Builder().url(
                url.replace("dc_rdid=", "dc_rdid=$userAdId")
                    .replace("dc_lat=", "dc_lat=0")
                    .replace(
                        "tag_for_child_directed_treatment=",
                        "tag_for_child_directed_treatment=0"
                    )
            ).build()
            okHttpClient.newCall(request).execute()
        }
    }
}
