package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product

class GetCheckoutStockChangedUseCase(val shoppingCart: ShoppingCart) {
    fun execute(productIds: List<String>): List<Product> {
        return shoppingCart.filter { item ->
            item.product.itemId in productIds
        }.distinct()
            .map { it.product }
    }
}
