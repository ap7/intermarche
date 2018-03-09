package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import io.reactivex.Completable
import io.reactivex.Single

class NetworkOrdersPlacedRepository(private val ordersPlacedApi: OrdersPlacedApi) : OrdersPlacedRepository {
    override fun placedOrders(accountId: String,
                              hasOnGoing: Boolean,
                              hasFulfilled: Boolean,
                              hasProductDetails: Boolean,
                              hasBillingAddress: Boolean,
                              resultCount: Int): Single<List<OrderPlaced>> {
        return ordersPlacedApi.ordersPlaced(accountId,
                                            hasOnGoing,
                                            hasFulfilled,
                                            hasProductDetails,
                                            hasBillingAddress,
                                            resultCount)
                .map { orderPlacedResponse -> orderPlacedResponse.toOrders() }
    }

    override fun cancelOrder(accountId: String, orderNumber: String): Completable {
        return ordersPlacedApi.cancelOrder(accountId, orderNumber)
    }

}