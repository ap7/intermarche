package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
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


interface PagedOrderPlacedRepository {
    fun getNextPage(accountId: String,
                    nextPage: Int,
                    size: Int = 100,
                    catalogTypes: List<CatalogType>,
                    orderStatus: List<String>?): Single<OrderPlacedPageResult>

    fun getOrderInfos(customerID: String, subOrderId: String): Single<OrderPlacedV2Created>

    fun cancelMkpOrder(customerId: String, subOrderId: String, items: List<Item>): Completable
}

