package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Single

interface CheckoutRepository {
    fun getDeliveryMethods(storeId: String): Single<DeliveryMethods>
    fun placeOrder(order: OrderPlacement): Single<OrderRecapWithCartItemSnap>
    fun placeOrderWithPayment(order: OrderPlacement): Single<OrderPaymentRedirection>
}