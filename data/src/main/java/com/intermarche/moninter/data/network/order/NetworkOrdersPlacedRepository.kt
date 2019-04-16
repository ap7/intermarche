package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import io.reactivex.Completable
import io.reactivex.Single

class NetworkOrdersPlacedRepository(private val ordersPlacedApi: OrdersPlacedApi) : OrdersPlacedRepository {
    override fun placedOrders(accountId: String,
                              withOnGoing: Boolean,
                              withFulfilled: Boolean,
                              withProductDetails: Boolean,
                              withStoreDetails: Boolean,
                              withBillingAddress: Boolean,
                              resultCount: Int,
                              storeId: String): Single<List<OrderPlaced>> {
        return ordersPlacedApi.ordersPlaced(accountId,
                                            withOnGoing,
                                            withFulfilled,
                                            withProductDetails,
                                            withStoreDetails,
                                            withBillingAddress,
                                            resultCount,
                                            pdvId = storeId)
                .map { orderPlacedResponse -> orderPlacedResponse.toOrders() }
    }

    override fun cancelOrder(accountId: String, orderNumber: String): Completable {
        return ordersPlacedApi.cancelOrder(accountId, orderNumber)
    }

}