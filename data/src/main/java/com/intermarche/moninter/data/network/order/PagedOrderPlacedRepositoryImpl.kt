package com.intermarche.moninter.data.network.order

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.resetPassword.getErrorCode
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.order.entity.CancelMkpItemRequest
import com.intermarche.moninter.data.network.order.entity.CancelMkpOrderRequest
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.order.OrderAlreadyConfirmedException
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import io.reactivex.Single
import java.io.InputStream

class PagedOrderPlacedRepositoryImpl(
    private val ordersPlacedApi: OrdersPlacedApi,
    private val gson: Gson,
    val days: String,
) : PagedOrderPlacedRepository {

    companion object {
        private const val CONFIRM_ORDER_ERROR_CODE = "NOT_RECEIVABLE_ORDER_STATUS"
    }

    override fun getNextPage(
        accountId: String,
        nextPage: Int,
        size: Int,
        catalogTypes: List<CatalogType>,
        orderStatus: List<String>?,
    ): Single<OrderPlacedPageResult> {
        return ordersPlacedApi.fetchPlacedOrderPage(
            accountId,
            OrderPlacedPageRequest(
                page = nextPage,
                size = size,
                catalogTypes = catalogTypes,
                orderStatus = orderStatus,
            ),
        ).map {
            it.toDomain(days)
        }
    }

    override suspend fun getOrderInfos(
        customerID: String,
        subOrderId: String,
        days: String,
    ): Result<OrderPlacedV2Created> {
        return executeSafeApiCall {
            ordersPlacedApi.fetchMkpOrderDetailsOrderPage(customerID, subOrderId)
        }.mapCatching {
            it.toDomain(days) as OrderPlacedV2Created
        }
    }

    override suspend fun cancelMkpOrder(
        customerId: String,
        subOrderId: String,
        items: List<Item>,
    ): Result<Unit> {
        val request = CancelMkpOrderRequest(
            items = items.map {
                CancelMkpItemRequest(id = it.id, price = it.price, quantity = it.quantity)
            },
        )
        return executeSafeApiResponse {
            ordersPlacedApi.cancelMkpOrder(
                accountId = customerId,
                subOrderId = subOrderId,
                request = request,
            )
        }
    }

    override suspend fun downloadMkpInvoice(
        customerId: String,
        subOrderId: String,
        invoiceId: String,
    ): Result<InputStream> = executeSafeApiResponse {
        ordersPlacedApi.downloadMkpInvoice(
            accountId = customerId,
            subOrderId = subOrderId,
            invoiceId = invoiceId,
        )
    }.mapCatching {
        it.byteStream()
    }

    override suspend fun confirmOrderReception(
        customerId: String,
        subOrderId: String,
    ): Result<Unit> {
        return executeSafeApiCall {
            ordersPlacedApi.confirmOrderReception(customerId, subOrderId)
        }.recoverCatching {
            throw if (it is BadRequestException) {
                val errorCode = it.getErrorCode(gson)
                if (errorCode == CONFIRM_ORDER_ERROR_CODE) {
                    OrderAlreadyConfirmedException()
                } else {
                    it
                }
            } else {
                it
            }
        }
    }
}
