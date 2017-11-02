package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import io.reactivex.Observable
import io.reactivex.ObservableEmitter

class ObservableShoppingCart(private val shoppingCart: ShoppingCart) : ShoppingCart by shoppingCart {

    private fun emitNewState(emitter: ObservableEmitter<Triple<Double, Int, Collection<Item>>>) {
        if (!emitter.isDisposed) emitter.onNext(Triple(totalPrice, countUnique, getItems()))
    }

    fun observe(): Observable<Triple<Double, Int, Collection<Item>>> {
        return Observable.create<Triple<Double, Int, Collection<Item>>> { emitter ->
            val listener = object : OnShoppingCartChangeListener {
                override fun onProductAdded(product: Product) = emitNewState(emitter)
                override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) = emitNewState(emitter)
                override fun onClear(items: Collection<Item>) = emitNewState(emitter)
                override fun onReset(items: Collection<Item>) = emitNewState(emitter)
            }
            emitNewState(emitter)
            emitter.setCancellable { removeListener(listener) }
            addListener(listener)
        }
    }
}

fun ShoppingCart.asObservable() = when (this) {
    is ObservableShoppingCart -> this
    else -> ObservableShoppingCart(this)
}.observe()
