package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.DataFormatException
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CustomerInfo
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.OrderRepository
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrderRepositoryImpl(
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val gson: Gson,
    private val countries: List<Country>,
    private val orderErrorMapper: ErrorMapper,
    private val validationErrorMapper: ErrorMapper,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val trackingContextCollector: PartnerTrackingContextCollector,
) : OrderRepository {

    override suspend fun offlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        storeId: String,
        isExceptionalFallback: Boolean?,
    ): Result<OrderResponse> = withContext(backgroundDispatcher) {
        trackingContextCollector.generateTrackingData(originType = OriginType.Purchase)
        executeSafeApiCall {
            checkoutTunnelApi.offlineOrder(
                customerId = customerInfo.id,
                request = checkoutData.toCheckoutRequest(storeId, customerInfo),
                isFallback = isExceptionalFallback == false,
                isExceptionalFallback = isExceptionalFallback == true,
            )
        }.mapCatching { orderJson ->
            trackingContextCollector.recycle()
            orderJson.toOrderResponse(countries)
        }.recoverCatching {
            throw orderErrorMapper.getErrorFromException(it)
        }
    }

    override suspend fun onlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        storeId: String,
        isRetry: Boolean,
    ): Result<String> = withContext(backgroundDispatcher) {
        trackingContextCollector.generateTrackingData(originType = OriginType.Purchase)
        executeSafeApiCall {
            checkoutTunnelApi.onlineOrder(
                customerInfo.id,
                checkoutData.toCheckoutRequest(storeId, customerInfo),
                isRetry,
            )
        }.mapCatching { orderJson ->
            trackingContextCollector.recycle()
            orderJson.url ?: throw DataFormatException("Missing payment url.")
        }.recoverCatching {
            throw orderErrorMapper.getErrorFromException(it)
        }
    }

    override suspend fun validateOrder(
        token: String,
        rcId: String,
        isRetry: Boolean,
    ): Result<OrderResponse> =
        withContext(backgroundDispatcher) {
            executeSafeApiCall {
                checkoutTunnelApi.validateOrder(rcId, OrderValidationRequestBody(token), isRetry)
            }.mapCatching { it.toOrderResponse(countries) }
                .recoverCatching { throw validationErrorMapper.getErrorFromException(it) }
        }
}
