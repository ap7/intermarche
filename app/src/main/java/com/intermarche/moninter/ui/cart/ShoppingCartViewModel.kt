package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.Single
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val checkoutRepository: CheckoutRepository,
                            private val userProfile: UserProfile,
                            private val locale: Locale,
                            shoppingCartSyncer: ShoppingCartSyncer) {

    init {
        shoppingCartSyncer.sync()
    }

    fun observeShoppingCart(): Observable<Triple<String, Int, Collection<Item>>> = shoppingCart.asObservable()
            .map { (price, count, items) -> Triple(PriceFormatter.format(locale, currency, price), count, items) }

    fun deleteFromShoppingCart(product: Product) {
        shoppingCart.delete(product)
    }

    fun addOrUpdateToShoppingCart(product: Product, quantity: Int) {
        shoppingCart.addOrUpdate(product, quantity)
    }

    fun clearShoppingCart() {
        shoppingCart.clear()
    }

    fun observeDeliverySlots(): Single<CheckoutMethods> {
        return checkoutRepository.getDeliveryMethods(userProfile.getDriveStore()!!.id)
                .map { validateCart(it) }
    }

    fun isUserLoggedIn() = userProfile.containsAccount()

    private fun validateCart(checkoutMethods: CheckoutMethods): CheckoutMethods {
        val minAmount = checkoutMethods.deliveryMethods.values.minBy { it.minAmount }?.minAmount ?: throw NoDeliveryOptionsException()
        return if (minAmount <= shoppingCart.totalPrice) checkoutMethods else throw MinimumOrderAmountNotReachedException(PriceFormatter.format(locale, currency, minAmount))
    }

    fun getCartSummary(): ShoppingCartSummary {
        return ShoppingCartSummary(shoppingCart.totalPrice,
                                   PriceFormatter.format(locale, currency, shoppingCart.totalPrice),
                                   shoppingCart.countTotal)
    }

    class MinimumOrderAmountNotReachedException(minDeliveryAmount: String) : BusinessException(minDeliveryAmount)
    class NoDeliveryOptionsException : BusinessException()
}
