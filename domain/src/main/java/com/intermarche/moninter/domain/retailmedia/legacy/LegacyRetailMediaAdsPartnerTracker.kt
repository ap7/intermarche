package com.intermarche.moninter.domain.retailmedia.legacy

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import io.reactivex.Completable

@Deprecated("Used only for FeatureFlipping, will be deleted  with FF")
interface LegacyRetailMediaAdsPartnerTracker {

    fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<Item>,
    ): Completable

    fun sendUrlsTag(urls: List<String?>): Completable
}
