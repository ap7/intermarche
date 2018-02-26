package com.intermarche.moninter.domain.order

import io.reactivex.Single


interface OrdersPlacedRepository {

    fun placedOrders(accountId: String,
                     hasOnGoing: Boolean = true,
                     hasFulfilled: Boolean = false,
                     hasProductDetails: Boolean = false,
                     hasBillingAddress: Boolean = false,
                     resultCount: Int): Single<List<OrderPlaced>>
}