package com.intermarche.moninter.domain.shopAnimations

import io.reactivex.Single

interface ShopAnimationsRepository {

    fun getHomeShopAnimations(
        idStore: String,
        forceLoad: Boolean = false,
    ): Single<List<ShopAnimation>>

    fun getOrderRecapAnimations(orderId: String): Single<List<ShopAnimation>>
}
