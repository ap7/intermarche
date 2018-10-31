package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.isEqualTo
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.utils.FourUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import com.intermarche.moninter.utils.tuple
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import java.util.Locale

class ShoppingCartViewModel(private val shoppingCart: ShoppingCart,
                            private val userProfile: UserProfile,
                            private val userSession: UserSession,
                            private val userStoresManager: UserStoresManager,
                            private val locale: Locale,
                            private val deliveryMethodsRepository: DeliveryMethodsRepository,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val androidResources: AndroidResources) {

    private val lastValorisation = BehaviorSubject.createDefault<Optional<PreOrderStatus>>(empty())

    fun syncCart(): Completable = shoppingCart.syncForCheckout()
            .doOnSuccess {
                lastValorisation.onNext(some(it))
            }
            .toCompletable()


    fun observeShoppingCart(): Observable<FourUple<UiCart, List<UiUniverse>, Boolean, UiCartBenefits?>> {
        return Observables.combineLatest(
                shoppingCart.observeItems().distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus(),
                lastValorisation) { items, universes, eCommerceStatus, preOrderStatus ->
            mapToCartUi(items, universes, eCommerceStatus, preOrderStatus)
        }
    }

    private fun mapToCartUi(items: Collection<Item>, universes: List<ProductCategory>, eCommerceStatus: Boolean, preOrderStatus: Optional<PreOrderStatus>):
            FourUple<UiCart, List<UiUniverse>, Boolean, UiCartBenefits?> {

        val uiBenefit = getBenefitsFromStatus(preOrderStatus, items)

        return tuple(shoppingCart.toUiCart(locale,
                                           currency,
                                           androidResources,
                                           userHasLoyaltyCard = isUserSignedIn &&
                                                   userProfile.hasLoyaltyCard(),
                                           isUserSignedIn = isUserSignedIn),
                     universes.map { it.toUiUniverse() },
                     eCommerceStatus,
                     uiBenefit)
    }

    private fun getBenefitsFromStatus(optPreOrder: Optional<PreOrderStatus>, items: Collection<Item>): UiCartBenefits? {
        if (optPreOrder.isPresent) {
            val preOrderStatus = optPreOrder.get()
            val valorizedItems = preOrderStatus.items
            if (valorizedItems.isEqualTo(items)) {
                return preOrderStatus.toUiCartBenefits(locale, currency, userProfile.hasLoyaltyCard())
            }
        }
        return null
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
                .flatMap { deliveryMethodsRepository.getDeliveryMethods(it.id) }
                .map { validateCart(it) }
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

    fun observeStore() = userStoresManager.observeStoreStatus()

}

