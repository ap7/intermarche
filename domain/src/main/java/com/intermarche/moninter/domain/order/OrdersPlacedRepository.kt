package com.intermarche.moninter.domain.order

import io.reactivex.Completable
import io.reactivex.Single


interface OrdersPlacedRepository {

    fun placedOrders(accountId: String,
                     withOnGoing: Boolean = true,
                     withFulfilled: Boolean = false,
                     withProductDetails: Boolean = false,
                     withStoreDetails: Boolean = false,
                     withBillingAddress: Boolean = false,
                     resultCount: Int,
                     storeId: String): Single<List<OrderPlaced>>

    fun cancelOrder(accountId: String, orderNumber: String): Completable
}