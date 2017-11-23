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

    fun deleteFromShoppingCart(product: Product){
        shoppingCart.delete(product)
    }

    fun addOrUpdateToShoppingCart(product: Product, quantity: Int) {
        shoppingCart.addOrUpdate(product, quantity)
    }

    fun clearShoppingCart() {
        shoppingCart.clear()
    }
}
