package com.intermarche.moninter.tools.analytics.relevanc

import androidx.annotation.Keep
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.Direction
import com.intermarche.moninter.core.analytics.Direction.LEFT
import com.intermarche.moninter.core.analytics.Direction.RIGHT
import com.intermarche.moninter.core.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.analytics.trackers.retailmedia.AdsRetailMediaTracker
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.tools.analytics.relevanc.TrackingRetailMediaAdsApi.Companion.SlideDirection
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.tools.network.executeRetrofitNoBodyApiResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RevelancAdsRetailMediaTracker(
    private val api: TrackingRetailMediaAdsApi,
    private val exceptionReporter: ExceptionReporter,
    private val scope: CoroutineScope = ProcessLifecycleOwner.get().lifecycleScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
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
        scope.launch(backgroundDispatcher) {
            adTrackingMetaData?.let { adTrackingData ->
                executeRetrofitNoBodyApiResponse {
                    api.trackAddToCartEvent(
                        auctionId = adTrackingData.auctionId,
                        quantity = newQuantity,
                        productId = product.idProduit,
                        price = product.price,
                        referer = adTrackingData.referer,
                        retailerId = adTrackingData.retailerId,
                        visitorId = adTrackingData.deviceHash,
                    )
                }.onFailure {
                    exceptionReporter.reportException(
                        RelevancApiFailException(
                            message = "Error Tracking Relevanc AddToCart" + it.message,
                            cause = it,
                        ),
                    )
                }
            }
        }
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
        scope.launch(backgroundDispatcher) {
            adTrackingMetaData?.let { adTrackingData ->
                executeRetrofitNoBodyApiResponse {
                    val orderEventData = AdPurchaseTrackEventJson(
                        orderId = orderId,
                        products = items.map { it.toRelevancAdPurchaseProductItemJson() },
                    )
                    api.trackPurchaseEvent(
                        referer = adTrackingData.referer,
                        retailerId = adTrackingData.retailerId,
                        visitorId = adTrackingData.deviceHash,
                        adPurchaseEvent = orderEventData,
                    )
                }.onFailure {
                    exceptionReporter.reportException(
                        RelevancApiFailException(
                            message = "Error Tracking Relevanc OrderConfirmation" + it.message,
                            cause = it,
                        ),
                    )
                }
            }
        }
    }

    override fun sendRetailMediaClick(retailMediaAd: RetailMediaAd) {
        scope.launch(backgroundDispatcher) {
            retailMediaAd.adTrackingMetaData?.let { adTrackingMetaData ->
                executeRetrofitNoBodyApiResponse {
                    api.trackClickEvent(
                        referer = adTrackingMetaData.referer,
                        retailerId = adTrackingMetaData.retailerId,
                        visitorId = adTrackingMetaData.deviceHash,
                        clickToken = adTrackingMetaData.clickToken,
                        auctionId = adTrackingMetaData.auctionId,
                    )
                }.onFailure {
                    exceptionReporter.reportException(
                        RelevancApiFailException(
                            message = "Error Tracking Relevanc Media Click" + it.message,
                            cause = it,
                        ),
                    )
                }
            }
        }
    }

    override fun sendRetailMediaInteraction(
        direction: Direction,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        scope.launch(backgroundDispatcher) {
            adTrackingMetaData?.let { adTrackingMetaData ->
                executeRetrofitNoBodyApiResponse {
                    api.trackSlideEvent(
                        referer = adTrackingMetaData.referer,
                        retailerId = adTrackingMetaData.retailerId,
                        visitorId = adTrackingMetaData.deviceHash,
                        auctionId = adTrackingMetaData.auctionId,
                        type = direction.toRelevancType(),
                    )
                }.onFailure {
                    exceptionReporter.reportException(
                        RelevancApiFailException(
                            message = "Error Tracking Relevanc Media Interaction" + it.message,
                            cause = it,
                        ),
                    )
                }
            }
        }
    }

    override fun sendRetailMediaImpression(retailMediaAd: RetailMediaAd) {
        scope.launch(backgroundDispatcher) {
            retailMediaAd.adTrackingMetaData?.let { adTrackingMetaData ->
                executeRetrofitNoBodyApiResponse {
                    api.trackImpressionEvent(
                        referer = adTrackingMetaData.referer,
                        retailerId = adTrackingMetaData.retailerId,
                        visitorId = adTrackingMetaData.deviceHash,
                        auctionId = adTrackingMetaData.auctionId,
                        impressionToken = adTrackingMetaData.impressionToken,
                    )
                }.onFailure {
                    exceptionReporter.reportException(
                        RelevancApiFailException(
                            message = "Error Tracking Relevanc Media Impression" + it.message,
                            cause = it,
                        ),
                    )
                }
            }
        }
    }
}

private fun Item.toRelevancAdPurchaseProductItemJson(): AdPurchaseProductItemJson {
    return AdPurchaseProductItemJson(
        id = this.product.idProduit,
        totalPrice = this.price,
        quantity = this.quantityIncrementCount,
    )
}

@SlideDirection
private fun Direction.toRelevancType(): Int {
    return when (this) {
        LEFT -> TrackingRetailMediaAdsApi.LEFT
        RIGHT -> TrackingRetailMediaAdsApi.RIGHT
    }
}

@Keep
class RelevancApiFailException(message: String = "", cause: Throwable) : Exception(message, cause)
