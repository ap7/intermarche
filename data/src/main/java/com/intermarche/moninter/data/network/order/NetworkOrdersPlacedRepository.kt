package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

class NetworkOrdersPlacedRepository(
    private val ordersPlacedApi: OrdersPlacedApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) :
    OrdersPlacedRepository {
    override fun placedOrders(
        accountId: String,
        withOnGoing: Boolean,
        withFulfilled: Boolean,
        withProductDetails: Boolean,
        withStoreDetails: Boolean,
        withBillingAddress: Boolean,
        resultCount: Int,
        storeId: String,
        numberOfMonths: Int?,
        year: Int?,
    ): Single<List<OrderPlaced>> {
        return ordersPlacedApi.ordersPlaced(
            accountId = accountId,
            withOnGoing = withOnGoing,
            withFulfilled = withFulfilled,
            withProductDetails = withProductDetails,
            withStoreDetails = withStoreDetails,
            withBillingAddress = withBillingAddress,
            resultsNumber = resultCount,
            pdvId = storeId,
            numberOfMonths = numberOfMonths,
            year = year,
        )
            .map { orderPlacedResponse -> orderPlacedResponse.toOrders() }
    }

    override fun cancelOrder(accountId: String, orderNumber: String): Completable {
        return ordersPlacedApi.cancelOrder(accountId, orderNumber)
    }

    override suspend fun downloadInvoice(invoiceUrl: String): Result<InputStream> =
        executeSafeApiResponse {
            ordersPlacedApi.downloadItmInvoice(invoiceUrl)
        }.mapCatching {
            it.byteStream()
        }

    override suspend fun getItmOrderDetail(
        orderId: String,
        accountId: String,
        storeId: String,
    ): Result<OrderPlaced> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            ordersPlacedApi.getItmOrderDetail(
                accountId,
                orderId,
                storeId,
            )
        }.mapCatching {
            it.toOrderPlaced()
        }
    }
}
