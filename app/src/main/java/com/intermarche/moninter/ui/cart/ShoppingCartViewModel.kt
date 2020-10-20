package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.DeliveryMethodsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.NoDeliveryOptionsException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.StorePaimentOnlineOnlyMaxReachedException
import com.intermarche.moninter.ui.checkout.MinModeOrderAmountException
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.FiveUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Locale

class ShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                            private val userProfile: UserProfile,
                            userSession: UserSession,
                            userStoresManager: UserStoresManager,
                            locale: Locale,
                            deliveryMethodsRepository: DeliveryMethodsRepository,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val onlinePreferences: OnlinePreferences,
                            private val androidResources: AndroidResources,
                            tagContext: TagContext) : BaseShoppingCartViewModel(shoppingCart = shoppingCart, userStoresManager = userStoresManager, deliveryMethodsRepository = deliveryMethodsRepository, locale = locale, userSession = userSession, tagContext = tagContext) {


    var listener: Listener? = null
    var onClearListener: ClearCartListener? = null

    fun syncCart(): Completable = shoppingCart.syncForCheckout()

    fun observeShoppingCart(carType: CartType = ITM): Observable<FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        return Observables.combineLatest(
                shoppingCart.observeItems(cartType = carType).distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus(),
                if (carType == ITM) shoppingCart.lastValorisationITM else shoppingCart.lastValorisationMKP) { items, universes, eCommerceStatus, preOrderStatus ->
            mapToCartUi(items, universes, eCommerceStatus, preOrderStatus, carType)
        }
    }

    private fun mapToCartUi(items: Collection<Item>, universes: List<ProductCategory>, eCommerceStatus: Boolean, preOrderStatus: Optional<PreOrderStatus>, carType: CartType):
            FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?> {
        uiCartBenefits = getBenefitsFromStatus(preOrderStatus)
        val animationsList: MutableList<ShopAnimation> = mutableListOf()
        val preOrderStatusAnimations = preOrderStatus.value?.animations
        val jackpotAnimations = preOrderStatus.value?.animations?.filter {
            it.isJackpotGame
        }
        val regularAnimations = preOrderStatus.value?.animations?.filter { !it.isJackpotGame }
        if (!jackpotAnimations.isNullOrEmpty()) {
            jackpotAnimations?.forEach { shopAnimation ->
                val consentChecked = onlinePreferences.isAnimationConsentAccepted(animationId = shopAnimation.id)
                shopAnimation.consentChecked = consentChecked
                animationsList.add(shopAnimation)
            }
            regularAnimations?.map {
                animationsList.add(it)
            }
        } else {
            preOrderStatusAnimations?.map {
                animationsList.add(it)
            }
        }

        val animations = animationsList.let { list ->
            ShoppingCartAnimationsViewModel(list, object : ShoppingCartAnimationsListener {
                override fun onJackpotChecked(checked: Boolean, animation: ShopAnimation) {
                    Timber.e("onJackpotChecked viewModel $checked")
                    onlinePreferences.saveConsentAnimation(animationId = animation.id, accepted = checked)
                    listener?.onJackpotChecked(checked, animation)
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

    fun buildCheckoutConflicts(): ValidationShoppingCartConflictFoundException {
        return ValidationShoppingCartConflictFoundException(DeliveryMethods(
                conflict = CheckoutConflicts(invalidAdvantagesProducts = ArrayList(), noStockProducts = ArrayList(), unavailableProducts = shoppingCart.getItems(ITM).filter {
                    !it.product.isAvailable
                }.map {
                    it.product.idProduit
                }.toJavaArrayList()
                )

        ), throwable = Throwable("build chechkout conflicts"), errorBody = null, message = "build chechkout conflicts")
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

    fun clearShoppingCart(carType: CartType) {
        onClearListener?.onClearCart(shoppingCart.getItems(carType).toList())
        if (carType == ITM) {
            shoppingCart.clearItm()
        } else {
            shoppingCart.reinitDetailsPaniers()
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
    class StorePaimentOnlineOnlyMaxReachedException(maxOrderAllow: String) : BusinessException(maxOrderAllow)

    fun observeAccount(): Observable<Account> {
        return Observable.create<Account> { emitter -> emitter.onNext(userProfile.getAccount()!!) }
    }

    fun observeStore() = userStoresManager.observeStoreStatus()

    fun getStockChanged(): List<Item> {
        val productIds = onlinePreferences.getStockChanged()
        if (productIds.isEmpty()) return emptyList()
        return productIds.mapNotNull { ean13 ->
            shoppingCart[ean13]
        }
    }

    interface Listener : ShoppingCartAnimationsListener


}

interface ClearCartListener {
    fun onClearCart(items: List<Item>)
}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

abstract class BaseShoppingCartViewModel(override val shoppingCart: ShoppingCart, val locale: Locale, val userStoresManager: UserStoresManager, val deliveryMethodsRepository: DeliveryMethodsRepository, userSession: UserSession, tagContext: TagContext) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {
    fun observeDeliverySlots(): Single<DeliveryMethods> {
        return userStoresManager.getStoreOrError()
                .flatMap { deliveryMethodsRepository.getDeliveryMethods(it.id) }
                .map { validateCart(it) }
    }

    private fun checkPaymentOptions(deliveryMethods: DeliveryMethods) {
        val paymentsOptions = deliveryMethods.deliveryMethods.values.flatMap { it.paymentsList }
        if (paymentsOptions.all { it.type == ONLINE && it.isBlockingOrderAmount }) {
            paymentsOptions.maxBy {
                it.maxOrderAmount
            }?.maxOrderAmount?.let {
                if (shoppingCart.totalPriceItm > it && LocalFeatureFlipping.isMaxOnlinePaymentEnabled()) throw StorePaimentOnlineOnlyMaxReachedException(PriceFormatter.format(locale, currency, it))
            }

        }

    }

    fun validateCart(deliveryMethods: DeliveryMethods, accessMode: AccessMode? = null): DeliveryMethods {
        checkPaymentOptions(deliveryMethods)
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
    fun getCartSummary(carType: CartType): ShoppingCartSummary {
        return ShoppingCartSummary(if (carType == ITM) shoppingCart.totalPriceItm else shoppingCart.totalPriceMkp,
                                   shoppingCart.countUniqueItm,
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



