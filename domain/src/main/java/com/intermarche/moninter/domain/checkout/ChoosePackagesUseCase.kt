package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart

class ChoosePackagesUseCase(
        private val data: CheckoutData,
        private val shoppingCart: ShoppingCart) {

    val requireCartSellers = data.deliveries.mkpDeliveryMethods!!.keys

}
