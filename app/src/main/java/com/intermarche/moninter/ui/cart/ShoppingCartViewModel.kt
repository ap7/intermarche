package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SyncerEvent.TriggerSyncEvent
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            shoppingCartSyncer: ShoppingCartSyncer) {

    init {
        shoppingCartSyncer.newEvent(TriggerSyncEvent)
    }

    fun observeShoppingCart() = shoppingCart.asObservable()

    fun updateShoppingCart(ean13: String, quantity: Int) {
        shoppingCart.update(ean13, quantity)
    }

    fun addToShoppingCart(product: Product, quantity: Int) {
        shoppingCart.add(product)
        if (quantity > 1) shoppingCart.update(product.ean13, quantity)
    }

    fun emptyShoppingCart() {
        shoppingCart.clear()
    }
}
