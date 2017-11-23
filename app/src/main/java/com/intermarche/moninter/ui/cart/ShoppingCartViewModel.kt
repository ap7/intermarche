package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.Single
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val checkoutRepository: CheckoutRepository,
                            private val localPreferences: LocalPreferences,
                            private val locale: Locale,
                            shoppingCartSyncer: ShoppingCartSyncer) {

    private var minDeliveryAmount: Double? = null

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

    fun observeDeliverySlots(): Single<CheckoutMethods> {
        return checkoutRepository.getDeliveryMethods(localPreferences.getDriveStore()!!.id)
                .map {
                    if (validateCart(it)) it else throw MinimumOrderAmountNotReachedException()
                }
    }

    private fun validateCart(checkoutMethods: CheckoutMethods): Boolean {
        minDeliveryAmount = checkoutMethods.accessModes.values.minBy { deliveryMethod: DeliveryMethod -> deliveryMethod.minAmount }?.minAmount
        return minDeliveryAmount?.let { it <= shoppingCart.totalPrice } == true
    }

    class MinimumOrderAmountNotReachedException : Exception()
}
