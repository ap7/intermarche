package com.intermarche.moninter.core.analytics.trackers.retailmedia

import androidx.annotation.WorkerThread
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.Direction
import com.intermarche.moninter.core.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.analytics.trackers.retailmedia.legacy.OldRetailMediaTracker
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

interface AdsRetailMediaTracker {

    @WorkerThread
    fun tagAddToCart(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        from: AddToCartFrom = AddToCartFrom.CLASSIC,
        isInDetails: Boolean = false,
        productNutrition: ProductNutrition? = null,
        searchProductData: SearchProductData? = null,
        adTrackingMetaData: AdTrackingMetaData? = null,
    )

    @WorkerThread
    fun sendOrderConfirmation(
        orderId: String,
        totalPrice: Double,
        orderType: String,
        itmOrderValue: Double,
        itmOrderId: String,
        items: List<Item>,
        adTrackingMetaData: AdTrackingMetaData?,
    )

    @WorkerThread
    fun sendRetailMediaClick(
        retailMediaAd: RetailMediaAd,
    )

    @WorkerThread
    fun sendRetailMediaInteraction(
        direction: Direction,
        adTrackingMetaData: AdTrackingMetaData?,
    )

    @WorkerThread
    fun sendRetailMediaImpression(
        retailMediaAd: RetailMediaAd,
    )
}

// Class used only for FF, will be deleted when FF is deleted.
class RetailMediaTrackerGateway(
    private val oldRetailMediaTracker: OldRetailMediaTracker,
    private val s2sAdsRetailMediaTracker: AdsRetailMediaTracker,
) : AdsRetailMediaTracker {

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
        resolveAdMediaTracker().tagAddToCart(
            product = product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            from = from,
            isInDetails = isInDetails,
            productNutrition = productNutrition,
            searchProductData = searchProductData,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun sendOrderConfirmation(
        orderId: String,
        totalPrice: Double,
        orderType: String,
        itmOrderValue: Double,
        itmOrderId: String,
        items: List<Item>,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        resolveAdMediaTracker().sendOrderConfirmation(
            orderId = orderId,
            totalPrice = totalPrice,
            orderType = orderType,
            itmOrderValue = itmOrderValue,
            itmOrderId = itmOrderId,
            items = items,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun sendRetailMediaClick(retailMediaAd: RetailMediaAd) {
        resolveAdMediaTracker().sendRetailMediaClick(retailMediaAd = retailMediaAd)
    }

    override fun sendRetailMediaInteraction(
        direction: Direction,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        resolveAdMediaTracker().sendRetailMediaInteraction(
            direction = direction,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun sendRetailMediaImpression(retailMediaAd: RetailMediaAd) {
        resolveAdMediaTracker().sendRetailMediaImpression(retailMediaAd = retailMediaAd)
    }

    @WorkerThread
    private fun resolveAdMediaTracker(): AdsRetailMediaTracker =
        if (FeatureFlippingConfig.isS2sRetailMediaEnabled()) {
            s2sAdsRetailMediaTracker
        } else {
            oldRetailMediaTracker
        }
}
