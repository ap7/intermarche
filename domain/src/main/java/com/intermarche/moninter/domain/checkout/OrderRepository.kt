package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartSnapshot
import io.reactivex.Single

interface OrderRepository {
    fun placeOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        cartSnapshot: CartSnapshot,
        isFallback: Boolean = false,
        isRetry: Boolean = false
    ): Single<OrderResponse>
}
