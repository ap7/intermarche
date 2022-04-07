package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.order.entity.CancelMkpItemRequest
import com.intermarche.moninter.data.network.order.entity.CancelMkpOrderRequest
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import io.reactivex.Single
import java.io.InputStream

class PagedOrderPlacedRepositoryImpl(
    private val ordersPlacedApi: OrdersPlacedApi,
    val days: String
) :
    PagedOrderPlacedRepository {
    override fun getNextPage(
        accountId: String,
        nextPage: Int,
        size: Int,
        catalogTypes: List<CatalogType>,
        orderStatus: List<String>?
    ): Single<OrderPlacedPageResult> {
        return ordersPlacedApi.fetchPlacedOrderPage(
            accountId,
            OrderPlacedPageRequest(
                page = nextPage,
                size = size,
                catalogTypes = catalogTypes,
                orderStatus = orderStatus
            )
        ).map {
            it.toDomain(days)
        }
    }

    override fun getOrderInfos(
        customerID: String,
        subOrderId: String,
        days: String
    ): Single<OrderPlacedV2Created> {
        return ordersPlacedApi.fetchMkpOrderDetailsOrderPage(customerID, subOrderId).map {
            it.toDomain(days) as OrderPlacedV2Created
        }
    }

    override suspend fun cancelMkpOrder(
        customerId: String,
        subOrderId: String,
        items: List<Item>
    ): Result<Unit> {
        val request = CancelMkpOrderRequest(
            items = items.map {
                CancelMkpItemRequest(id = it.id, price = it.price, quantity = it.quantity)
            }
        )
        return executeSafeApiResponse {
            ordersPlacedApi.cancelMkpOrder(
                accountId = customerId,
                subOrderId = subOrderId,
                request = request
            )
        }
    }

    override suspend fun downloadMkpInvoice(
        customerId: String,
        subOrderId: String,
        invoiceId: String
    ): Result<InputStream> =
        executeSafeApiResponse {
            ordersPlacedApi.downloadMkpInvoice(
                accountId = customerId,
                subOrderId = subOrderId,
                invoiceId = invoiceId
            )
        }.mapCatching {
            it.byteStream()
        }
}
