package com.intermarche.moninter.domain.checkout

interface OrderRepository {
    suspend fun offlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        storeId: String,
        isExceptionalFallback: Boolean? = null,
    ): Result<OrderResponse>

    suspend fun onlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        storeId: String,
        isRetry: Boolean = false,
    ): Result<String>

    suspend fun validateOrder(token: String, rcId: String, isRetry: Boolean): Result<OrderResponse>
}
