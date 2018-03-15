package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.ShoppingCartOpening
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.Single
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val checkoutRepository: CheckoutRepository,
                            private val userProfile: UserProfile,
                            private val userSession: UserSession,
                            private val locale: Locale,
                            private val appLifecycleSyncer: AppLifecycleSyncer) {
    init {
        if (isUserSignedIn())
            if (eCommerceAvailable) appLifecycleSyncer.processLifecycleEvent(ShoppingCartOpening())
            else clearLocalShoppingCart() // Maybe we'll have an empty list with no ecommerce store later... to be continued
    }

    fun observeShoppingCart(): Observable<ShoppingCartModel> = shoppingCart.asObservable()
            .map { (price, count, items) -> ShoppingCartModel(PriceFormatter.format(locale, currency, price), count, items) }

    fun deleteFromShoppingCart(product: Product) {
        shoppingCart.delete(product)
    }

    fun addOrUpdateToShoppingCart(product: Product, quantity: Int) {
        shoppingCart.addOrUpdate(product, quantity)
    }

    fun clearShoppingCart() {
        shoppingCart.clear()
    }

    private fun clearLocalShoppingCart() {
        shoppingCart.setItems(emptyList())
    }

    fun observeDeliverySlots(): Single<DeliveryMethods> {
        return checkoutRepository.getDeliveryMethods(userProfile.getDriveStore()!!.id)
                .map { validateCart(it) }
    }

    val eCommerceAvailable: Boolean
        get() = userProfile.getDriveStore()!!.eCommerceIsAvailable()

    fun isUserSignedIn() = userSession.isSignedIn()
    fun signOut() = userSession.signOut()

    private fun validateCart(deliveryMethods: DeliveryMethods): DeliveryMethods {
        val minAmount = deliveryMethods.deliveryMethods.values.minBy { it.minAmount }?.minAmount
                ?: throw NoDeliveryOptionsException()
        return if (minAmount <= shoppingCart.totalPrice) deliveryMethods else throw MinimumOrderAmountNotReachedException(PriceFormatter.format(locale, currency, minAmount))
    }

    fun getCartSummary(): ShoppingCartSummary {
        return ShoppingCartSummary(shoppingCart.totalPrice,
                                   shoppingCart.countTotal)
    }

    data class ShoppingCartModel(val priceLabel: String, val itemCount: Int, val products: Collection<Item>)

    class MinimumOrderAmountNotReachedException(minDeliveryAmount: String) : BusinessException(minDeliveryAmount)
    class NoDeliveryOptionsException : BusinessException()

    fun observeAccount(): Observable<Account> {
        return Observable.create<Account> { emitter -> emitter.onNext(userProfile.getAccount()!!) }
    }
}
