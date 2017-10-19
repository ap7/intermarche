package com.intermarche.moninter.core.cart

import com.intermarche.moninter.data.ShoppingCart

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart) {

    fun observeShoppingCart() = shoppingCart.observe()
}
