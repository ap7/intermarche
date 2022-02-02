package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Single

interface RetailMediaRepository {
    fun fetchAds(request: RetailMediaRequest): Single<Optional<RetailMediaAd>>
    fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<ShoppingCart.Item>,
        userAdId: String
    ): Completable

    fun sendUrlTag(url: String, userAdId: String): Completable
}
