package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.ShoppingCartOpening
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val checkoutRepository: CheckoutRepository,
                            private val userProfile: UserProfile,
                            private val userSession: UserSession,
                            private val userStoresManager: UserStoresManager,
                            private val locale: Locale,
                            private val syncAccountInteractor: SyncAccountInteractor,
                            private val appLifecycleSyncer: AppLifecycleSyncer,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val androidResources: AndroidResources) {

    init {
        syncCart()
    }

    fun syncCart() {
        if (isUserSignedIn) appLifecycleSyncer.processLifecycleEvent(ShoppingCartOpening())
    }

    fun observeShoppingCart(): Observable<Triple<UiCart, List<UiUniverse>, Boolean>> {

        return Observables.combineLatest(shoppingCart.asObservable(),
                                         productCategoryRepository.observeUniverses(),
                                         observeStoreEcommerceStatus())
                .map { (shoppingCart, universes, eCommerceStatus) ->
                    mapToCartUi(shoppingCart, universes, eCommerceStatus)
                }
    }

    private fun mapToCartUi(shoppingCart: ShoppingCartModel, universes: List<ProductCategory>, eCommerceStatus: Boolean):
            Triple<UiCart, List<UiUniverse>, Boolean> {
        return Triple(shoppingCart.toUiCart(locale,
                                            currency,
                                            androidResources,
                                            userHasLoyaltyCard = isUserSignedIn && userProfile.hasLoyaltyCard(),
                                            acceptsSubstitution = isUserSignedIn && shoppingCart.acceptsSubstitution),
                      universes.map { it.toUiUniverse() },
                      eCommerceStatus)
    }

    fun deleteFromShoppingCart(product: Product) {
        shoppingCart.delete(product, needsValorization = true)
    }

    fun addOrUpdateToShoppingCart(product: Product, quantity: Int) {
        shoppingCart.addOrUpdate(product, quantity, needsValorization = true)
    }

    fun clearShoppingCart() {
        shoppingCart.clear()
    }

    fun observeDeliverySlots(): Single<DeliveryMethods> {
        return userStoresManager.getStoreOrError()
                .flatMap { checkoutRepository.getDeliveryMethods(it.id) }
                .map { validateCart(it) }
    }

    fun updateSubstitution(acceptsSubstitution: Boolean) {
        shoppingCart.updateCartSubstitutionStatus(acceptsSubstitution = acceptsSubstitution)
    }

    val isUserSignedIn: Boolean
        get() = userSession.isSignedIn()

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

    private fun observeStoreEcommerceStatus() = userStoresManager.observeStoreStatus()
            .map { status ->
                when (status) {
                    is StorePresent -> status.store.eCommerceIsAvailable()
                    else -> false
                }
            }

    class MinimumOrderAmountNotReachedException(minDeliveryAmount: String) : BusinessException(minDeliveryAmount)
    class NoDeliveryOptionsException : BusinessException()

    fun observeAccount(): Observable<Account> {
        return Observable.create<Account> { emitter -> emitter.onNext(userProfile.getAccount()!!) }
    }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()

    fun observeStore() = userStoresManager.observeStoreStatus()

}

