package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.OnShoppingCartChangeListener
import com.intermarche.moninter.domain.product.Product
import io.reactivex.Observable
import io.reactivex.ObservableEmitter
import org.threeten.bp.LocalDateTime

class ObservableShoppingCart(private val shoppingCart: ShoppingCart) : ShoppingCart by shoppingCart {

    private fun emitNewState(emitter: ObservableEmitter<ShoppingCartModel>) {
        if (!emitter.isDisposed) emitter.onNext(
                ShoppingCartModel(totalPrice,
                                  countUnique,
                                  getItems(),
                                  totalLoyaltyCardBenefit,
                                  totalDiscount,
                                  hasContentChanged,
                                  acceptsSubstitution
                ))
    }

    fun observe(): Observable<ShoppingCartModel> {
        return Observable.create<ShoppingCartModel> { emitter ->
            val listener = object : OnShoppingCartChangeListener {
                override fun onProductAdded(product: Product, quantity: Int) = emitNewState(emitter)
                override fun onProductUpdated(product: Product, previousQuantity: Int, newQuantity: Int) = emitNewState(emitter)
                override fun onClear() = emitNewState(emitter)
                override fun onReset(items: Collection<Item>) = emitNewState(emitter)
                override fun onProductsUpdated(oldToNewItems: Collection<Pair<Item, Item>>, date: LocalDateTime) = emitNewState(emitter)
                //TODO Useful later to update each cart element
                /*override fun onProductSubstitutionStatusUpdate(product: Product, acceptsSubstitution: Boolean) = emitNewState(emitter)*/
                override fun onCartSubstitutionStatusUpdate(items: Collection<Item>, acceptsSubstitution: Boolean) = emitNewState(emitter)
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

data class ShoppingCartModel(val price: Double,
                             val itemCount: Int,
                             val products: Collection<Item>,
                             val totalLoyaltyCardBenefit: Double?,
                             val totalDiscount: Double?,
                             val hasProductsChanged: Boolean,
                             val acceptsSubstitution: Boolean)