package com.intermarche.moninter.domain.checkout.newcheckout

import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.checkout.CheckoutData
import io.reactivex.Single

interface OrderRepository {
    fun placeOrder(customerInfo: CustomerInfo, checkoutData: CheckoutData, cartSnapshot: CartSnapshot, isFallback: Boolean = false): Single<OrderResponse>

}