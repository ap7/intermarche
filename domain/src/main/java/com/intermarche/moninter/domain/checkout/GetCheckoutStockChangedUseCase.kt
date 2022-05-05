package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart

class GetCheckoutStockChangedUseCase(val shoppingCart: ShoppingCart) {
    fun execute(productIds: List<String>): List<ShoppingCart.Item> {
        return shoppingCart.filter { item ->
            item.product.itemId in productIds
        }.distinct()
    }
}
