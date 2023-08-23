package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
import io.reactivex.Completable
import io.reactivex.Single
import java.io.InputStream

interface OrdersPlacedRepository {

    fun placedOrders(
        accountId: String,
        withOnGoing: Boolean = true,
        withFulfilled: Boolean = false,
        withProductDetails: Boolean = false,
        withStoreDetails: Boolean = false,
        withBillingAddress: Boolean = false,
        resultCount: Int,
        storeId: String,
        numberOfMonths: Int? = null,
        year: Int? = null,
    ): Single<List<OrderPlaced>>

    fun cancelOrder(accountId: String, orderNumber: String): Completable

    suspend fun downloadInvoice(invoiceUrl: String): Result<InputStream>

    suspend fun getItmOrderDetail(
        orderId: String,
        accountId: String,
        storeId: String,
    ): Result<OrderPlaced>
}

interface PagedOrderPlacedRepository {
    fun getNextPage(
        accountId: String,
        nextPage: Int,
        size: Int = 100,
        catalogTypes: List<CatalogType>,
        orderStatus: List<String>?,
    ): Single<OrderPlacedPageResult>

    suspend fun getOrderInfos(
        customerID: String,
        subOrderId: String,
        days: String,
    ): Result<OrderPlacedV2Created>

    suspend fun cancelMkpOrder(
        customerId: String,
        subOrderId: String,
        items: List<Item>,
    ): Result<Unit>

    suspend fun downloadMkpInvoice(
        customerId: String,
        subOrderId: String,
        invoiceId: String,
    ): Result<InputStream>

    suspend fun confirmOrderReception(
        customerId: String,
        subOrderId: String,
    ): Result<Unit>
}

class OrderAlreadyConfirmedException : Throwable()
