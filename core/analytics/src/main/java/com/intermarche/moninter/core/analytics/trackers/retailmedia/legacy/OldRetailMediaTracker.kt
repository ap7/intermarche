package com.intermarche.moninter.core.analytics.trackers.retailmedia.legacy

import android.annotation.SuppressLint
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.BuildConfig
import com.intermarche.moninter.core.analytics.Direction
import com.intermarche.moninter.core.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.analytics.trackers.pixie.PixieTagManager
import com.intermarche.moninter.core.analytics.trackers.retailmedia.AdsRetailMediaTracker
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.legacy.LegacyRetailMediaAdsPartnerTracker
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.isFrFlavor
import timber.log.Timber

@Deprecated("Code moved from TagManager to simplify FF, will be deleted with S2S FF clean")
class OldRetailMediaTracker(
    private val pixieTagManager: PixieTagManager,
    private val legacyRetailMediaAdsPartnerTracker: LegacyRetailMediaAdsPartnerTracker,
) : AdsRetailMediaTracker {

    override fun sendOrderConfirmation(
        orderId: String,
        totalPrice: Double,
        orderType: String,
        itmOrderValue: Double,
        itmOrderId: String,
        items: List<Item>,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        if (items.isNotEmpty()) {
            sendOrderFloodlight(orderId, totalPrice = itmOrderValue, items)
        }
        pixieTagManager.sendPurchase(orderId = orderId, items = items)
    }

    override fun sendRetailMediaImpression(
        retailMediaAd: RetailMediaAd,
    ) {
        sendRetailMediaUrlTags(retailMediaAd.impressionTrackers)
    }

    override fun sendRetailMediaClick(
        retailMediaAd: RetailMediaAd,
    ) {
        sendRetailMediaUrlTags(retailMediaAd.clickTrackers)
    }

    override fun sendRetailMediaInteraction(
        direction: Direction,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        adTrackingMetaData?.auctionId?.let { auctionId ->
            pixieTagManager.sendUserAdsInteraction(auctionId, direction)
        }
    }

    override fun tagAddToCart(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        from: AddToCartFrom,
        isInDetails: Boolean,
        productNutrition: ProductNutrition?,
        searchProductData: SearchProductData?,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        val auctionId = adTrackingMetaData?.auctionId.orEmpty()
        if (auctionId.isNotBlank() && newQuantity > 0) {
            pixieTagManager.sendAddToCart(product, auctionId, newQuantity)
        }
    }

    @SuppressLint("CheckResult")
    private fun sendRetailMediaUrlTags(urls: List<String>?) {
        if (urls.isNullOrEmpty()) return
        legacyRetailMediaAdsPartnerTracker.sendUrlsTag(urls)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.io())
            .subscribe({
                Timber.d("retail media url sent")
            }, {
                Timber.e("retail media url $it")
            })
    }

    @SuppressLint("CheckResult")
    private fun sendOrderFloodlight(orderId: String, totalPrice: Double, items: List<Item>) {
        if (isFrFlavor()) {
            legacyRetailMediaAdsPartnerTracker.sendOrderTag(
                BuildConfig.DEBUG,
                orderId = orderId,
                orderAmount = totalPrice,
                items = items,
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    Timber.d("Floodlight sent")
                }, {
                    Timber.e("Floodlight error $it")
                })
        }
    }
}
