package com.intermarche.moninter.domain.retailmedia.legacy

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import io.reactivex.Completable
import io.reactivex.Single

@Deprecated("Used only for FF")
interface OldRetailMediaRepository {
    fun fetchAds(requests: List<RetailMediaRequest>): Single<List<RetailMediaAd>>
    fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<ShoppingCart.Item>,
        userAdId: String,
    ): Completable

    fun sendUrlTag(url: String): Completable
}
