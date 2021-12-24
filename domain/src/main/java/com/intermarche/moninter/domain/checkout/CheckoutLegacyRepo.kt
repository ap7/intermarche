package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import io.reactivex.Single

interface CheckoutLegacyRepo {
    fun placeOrder(
        order: OrderPlacement,
        cartSnapshot: CartSnapshot,
        customerInfo: CustomerInfo
    ): Single<OrderResponseLegacy>
}
