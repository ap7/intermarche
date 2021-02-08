package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import io.reactivex.Single

class GetCheckoutStockChangedUseCase(val shoppingCart: ShoppingCart){
    fun execute(productIds:List<String>): List<Item> {
        return shoppingCart.filter {
                item -> item.product.itemId in productIds
        }.distinct()
    }
}