package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartSnapshot

interface OrderRepository {
    suspend fun offlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        cartSnapshot: CartSnapshot,
        storeId: String,
        isExceptionalFallback: Boolean? = null
    ): Result<OrderResponse>

    suspend fun onlineOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        cartSnapshot: CartSnapshot,
        storeId: String,
        isRetry: Boolean = false
    ): Result<String>

    suspend fun validateOrder(token: String, rcId: String, isRetry: Boolean): Result<OrderResponse>
}
