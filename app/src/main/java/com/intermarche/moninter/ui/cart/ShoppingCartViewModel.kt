package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val locale: Locale,
                            shoppingCartSyncer: ShoppingCartSyncer) {

    init {
        shoppingCartSyncer.sync()
    }

    fun observeShoppingCart(): Observable<Triple<String, Int, Collection<Item>>> = shoppingCart.asObservable()
            .map { (price, count, items) -> Triple(PriceFormatter.format(locale, currency, price), count, items) }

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
