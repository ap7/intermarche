package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart

class GetCheckoutStockChangedUseCase(val checkoutInfosRepository: CheckoutInfosRepository) {
    fun execute(productIds: List<String>): List<ShoppingCart.Item> {
        val deliveries = checkoutInfosRepository.checkoutData.deliveries
        val itmItems = deliveries.itmDeliveryMethods?.cart
            ?.items?.filter { item ->
                item.product.itemId in productIds
            } ?: emptyList()

        val mkpItems = deliveries.mkpDeliveries?.flatMap {
            it.cart.items.filter { item ->
                item.product.itemId in productIds
            }
        } ?: emptyList()

        return itmItems + mkpItems
    }
}
