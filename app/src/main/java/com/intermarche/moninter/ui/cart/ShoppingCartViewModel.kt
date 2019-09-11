package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.CART_TYPE
import com.intermarche.moninter.domain.cart.CART_TYPE.ITM
import com.intermarche.moninter.domain.cart.CART_TYPE.MKP
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.NoDeliveryOptionsException
import com.intermarche.moninter.ui.checkout.MinModeOrderAmountException
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.utils.FiveUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.*
import kotlin.collections.ArrayList

class ShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                            private val userProfile: UserProfile,
                            userSession: UserSession,
                            userStoresManager: UserStoresManager,
                            locale: Locale,
                            deliveryMethodsRepository: DeliveryMethodsRepository,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val onlinePreferences: OnlinePreferences,
                            private val androidResources: AndroidResources) : BaseShoppingCartViewModel(shoppingCart = shoppingCart, userStoresManager = userStoresManager, deliveryMethodsRepository = deliveryMethodsRepository, locale = locale, userSession = userSession) {


    var listener: Listener? = null

    fun syncCart(): Completable = shoppingCart.syncForCheckout()

    fun observeShoppingCart(carType: CART_TYPE = ITM): Observable<FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        return Observables.combineLatest(
                shoppingCart.observeItems(cartType = carType).distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus(),
                shoppingCart.lastValorisation) { items, universes, eCommerceStatus, preOrderStatus ->
            mapToCartUi(items, universes, eCommerceStatus, preOrderStatus, carType)
        }
    }

    fun mapToCartUi(items: Collection<Item>, universes: List<ProductCategory>, eCommerceStatus: Boolean, preOrderStatus: Optional<PreOrderStatus>, carType: CART_TYPE):
            FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?> {
        uiCartBenefits = getBenefitsFromStatus(preOrderStatus)
        val animationsList: MutableList<ShopAnimation> = mutableListOf()
        val preOrderStatusAnimations = preOrderStatus.value?.animations
        val jackpotAnimation = preOrderStatus.value?.animations?.firstOrNull {
            it.isJackpotGame
        }
        if (jackpotAnimation != null) {
            val consentChecked = onlinePreferences.isAnimationConsentAccepted(animationId = jackpotAnimation.id)
            jackpotAnimation.consentChecked = consentChecked
            animationsList.add(jackpotAnimation)
            val textBuilder = StringBuilder()
            textBuilder.append("<b>${jackpotAnimation.text}</b> ${jackpotAnimation.footerText?:""}")
            jackpotAnimation.text = textBuilder.toString()
            preOrderStatusAnimations?.filter {
                it.id != jackpotAnimation.id
            }?.map {
                animationsList.add(it)
            }

        } else {
            preOrderStatusAnimations?.map {
                animationsList.add(it)
            }
        }
        val animations = animationsList.let { list ->
            ShoppingCartAnimationsViewModel(list, object : ShoppingCartAnimationsListener {
                override fun onJackpotChecked(checked: Boolean, animationId: Int) {
                    Timber.e("onJackpotChecked viewModel $checked")
                    onlinePreferences.saveConsentAnimation(animationId = animationId, accepted = checked)
                }

                override fun onGotoShop(shopId: String) {
                    listener?.onGotoShop(shopId)
                }

                override fun onGotoUrl(url: String) {
                    listener?.onGotoUrl(url)
                }
            })
        }

        return FiveUple(items.toUiCart(locale,
                                       currency,
                                       androidResources,
                                       totalPrice = if (carType == ITM) shoppingCart.totalPriceItm else shoppingCart.totalPriceMkp,
                                       isUserSignedIn = isUserSignedIn),
                        universes,
                        eCommerceStatus,
                        uiCartBenefits,
                        animations)
    }


    fun deleteUnavailableItems(): List<Pair<Product, Int>> {
        val unAvailable = shoppingCart.getItems(ITM).filter { !it.product.isAvailable }
        val undoRemove = unAvailable
                .map {
                    Pair(it.product, it.quantityIncrementCount)
                }
        deleteListItems(items = unAvailable)
        return undoRemove
    }

    private fun deleteListItems(items: List<Item>) {
        shoppingCart.delete(items)
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) {
        productsQuantity.forEach {
            updateItemQuantity(product = it.first, newQuantity = it.second, withSync = false)
        }
        syncCart()
    }

    fun shouldShowCheckoutConflictScreen(): Boolean {
        return shoppingCart.getItems(ITM).any { !it.product.isAvailable }
    }

    fun buildFilledSynchronizedItems(): FilledSynchronizedItems {
        val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = ArrayList(), noStockProducts = ArrayList(), unavailableProducts = shoppingCart.getItems(ITM).filter {
            !it.product.isAvailable
        }.map {
            it.product.idProduit
        }.toJavaArrayList()
        )
        var amount = 0.0
        shoppingCart.getItems(ITM).filter {
            !it.product.isAvailable
        }.map {
            amount += it.price
        }
        return FilledSynchronizedItems(lastSynchronizedDateTime = now(), acceptsSubstitution = true, amount = amount, animations = null, invalid = checkoutConflicts, items = shoppingCart.getItems(ITM).filter {
            !it.product.isAvailable
        }.toJavaArrayList(), totalDiscount = null, totalLoyaltyCardBenefit = null)
    }

    private fun getBenefitsFromStatus(optPreOrder: Optional<PreOrderStatus>): UiCartBenefits? {
        if (optPreOrder.isPresent) {
            val preOrderStatus = optPreOrder.get()
            return preOrderStatus.toUiCartBenefits(locale, currency, userProfile.hasLoyaltyCard())
        }
        return null
    }

    fun clearJackpot() {
        onlinePreferences.removeConsentAnimation()
    }

    fun clearShoppingCart(carType: CART_TYPE) {
        if (carType == ITM) {
            shoppingCart.clearItm()
        } else {
            deleteListItems(items = shoppingCart.getItems(MKP).toList())
        }
    }

    fun addOrUpdateComment(product: Product, comment: String) {
        shoppingCart.addOrUpdateComment(product = product, comment = comment)
    }

    fun updateValorizationNeeds(needsValorization: Boolean) {
        shoppingCart.updateValorizationNeed(needsValorization)
    }


    val isUserSignedIn: Boolean
        get() = userSession.isSignedIn()


    class MinimumOrderAmountNotReachedException(minDeliveryAmount: String) : BusinessException(minDeliveryAmount)
    class NoDeliveryOptionsException : BusinessException()

    fun observeAccount(): Observable<Account> {
        return Observable.create<Account> { emitter -> emitter.onNext(userProfile.getAccount()!!) }
    }

    fun observeStore() = userStoresManager.observeStoreStatus()


    interface Listener : ShoppingCartAnimationsListener

}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

abstract class BaseShoppingCartViewModel(override val shoppingCart: ShoppingCart, val locale: Locale, val userStoresManager: UserStoresManager, val deliveryMethodsRepository: DeliveryMethodsRepository, userSession: UserSession) : QuantityPickerViewModel(shoppingCart, userSession) {
    fun observeDeliverySlots(): Single<DeliveryMethods> {
        return userStoresManager.getStoreOrError()
                .flatMap { deliveryMethodsRepository.getDeliveryMethods(it.id) }
                .map { validateCart(it) }
    }

    fun validateCart(deliveryMethods: DeliveryMethods, accessMode: AccessMode? = null): DeliveryMethods {
        val minAmount = deliveryMethods.deliveryMethods.values.minBy { it.minAmount }?.minAmount
                ?: throw NoDeliveryOptionsException()
        if (minAmount > shoppingCart.totalPriceItm) {
            throw MinimumOrderAmountNotReachedException(PriceFormatter.format(locale, currency, minAmount))
        }
        if (accessMode != null) {
            if (deliveryMethods.deliveryMethods.containsKey(accessMode)) {
                deliveryMethods.deliveryMethods[accessMode]?.minAmount?.let {
                    if (it > shoppingCart.totalPriceItm) {
                        throw MinModeOrderAmountException(PriceFormatter.format(locale, currency, it))
                    }
                }
            }
        }
        return deliveryMethods
    }

    var uiCartBenefits: UiCartBenefits? = null
    fun getCartSummary(carType: CART_TYPE): ShoppingCartSummary {
        return ShoppingCartSummary(if (carType == ITM) shoppingCart.totalPriceItm else shoppingCart.totalPriceMkp,
                                   shoppingCart.countUnique,
                                   uiCartBenefits)
    }


    fun observeStoreEcommerceStatus(): Observable<Boolean> = userStoresManager.observeStoreStatus()
            .map { status ->
                when (status) {
                    is StorePresent -> status.store.eCommerceIsAvailable()
                    else -> false
                }
            }

    fun signOut() = userSession.signOut()


}


enum class ShoppingCartType {
    TWO_PANIER, INTERMARCHE, PARTENAIRES, EMPTY
}
