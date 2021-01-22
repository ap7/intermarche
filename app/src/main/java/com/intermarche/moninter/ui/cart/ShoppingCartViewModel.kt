package com.intermarche.moninter.ui.cart

import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.CommonConflictFoundException
import com.intermarche.moninter.data.network.ShoppingCartConflictFoundException
import com.intermarche.moninter.data.network.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.NoDeliveryOptionsException
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.StorePaimentOnlineOnlyMaxReachedException
import com.intermarche.moninter.ui.checkout.MinModeOrderAmountException
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.FiveUple
import com.intermarche.moninter.utils.FourUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.combineLatest
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale

class ShoppingCartViewModel(override val shoppingCart: ShoppingCart,
                            private val userProfile: UserProfile,
                            userSession: UserSession,
                            userStoresManager: UserStoresManager,
                            locale: Locale,
                            getDeliveriesUseCase: GetDeliveriesUseCase,
                            private val productCategoryRepository: ProductCategoryRepository,
                            private val onlinePreferences: OnlinePreferences,
                            private val androidResources: AndroidResources,
                            tagContext: TagContext) : BaseShoppingCartViewModel(shoppingCart = shoppingCart, userStoresManager = userStoresManager, deliveriesUseCase = getDeliveriesUseCase, locale = locale, userSession = userSession, tagContext = tagContext) {


    var listener: Listener? = null
    var clearLiveData = MutableLiveData<List<Item>>()

    fun isPresentAlcoholProduct(): Boolean = shoppingCart.isPresentAlcoholProduct()

    fun syncCart(): Completable = userStoresManager.getStoreOrError().flatMapCompletable {

        if (it.eCommerceIsAvailable()){
            shoppingCart.syncForCheckout()
        }
        else{
            Completable.error(NotECommerceStoreException)
        }
    }

    fun observeShoppingCart(carType: CartType = ITM): Observable<FiveUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        return Observables.combineLatest(
                shoppingCart.observeItems(cartType = carType).distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus()) { items, universes, eCommerceStatus ->
            mapToCartUi(items, universes, eCommerceStatus, if (carType == ITM) shoppingCart.lastValorisationITM else shoppingCart.lastValorisationMKP, carType)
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

        val animations = ShoppingCartAnimationsViewModel(animationsList, object : ShoppingCartAnimationsListener {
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

    fun observeShoppingCartV2(): Observable<Pair<Boolean, Map<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>>>> {
        return Observables.combineLatest(
                shoppingCart.observeItemsCarts().distinctUntilChanged(),
                productCategoryRepository.observeUniverses(),
                observeStoreEcommerceStatus()
                ) { sellerToItems, universes, eCommerceStatus ->
            eCommerceStatus to mapToCartUiV2(sellerToItems, universes,shoppingCart.lastValorisationForCartsV2 )
        }
    }

    private fun mapToCartUiV2(sellerToItems: MutableMap<CartSeller, List<Item>>, universes: List<ProductCategory>, allPreOrderStatus: Optional<MutableMap<String, PreOrderStatus>>):
            Map<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        val map = HashMap<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>>()


        sellerToItems.forEach { entry ->
            var preOrderStatus: PreOrderStatus? = null
            if (allPreOrderStatus.isPresent) {
                preOrderStatus = allPreOrderStatus.get()[entry.key.id]
            }
            val uiBenefits = getBenefitsFromStatus(Optional(preOrderStatus))?.also { uiCartBenefits ->
                uiSellerCartBenefits[entry.key.id] = uiCartBenefits
            }
            val animationsList: MutableList<ShopAnimation> = mutableListOf()
            val preOrderStatusAnimations = preOrderStatus?.animations
            val jackpotAnimations = preOrderStatus?.animations?.filter {
                it.isJackpotGame
            }
            val regularAnimations = preOrderStatus?.animations?.filter { !it.isJackpotGame }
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

            val animations = ShoppingCartAnimationsViewModel(animationsList, object : ShoppingCartAnimationsListener {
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

            map.put(entry.key.id, FourUple(entry.value.toUiCartV2(entry.key.name
                                                                          ?: entry.key.id, locale, currency, androidResources, preOrderStatus?.totalDiscount
                                                                          ?: 0.0, shoppingCart.getCartPrice(entry.key.id), isUserSignedIn), universes,
                                           uiBenefits,
                                           animations))
        }

        return map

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

    private fun shouldShowCheckoutConflictScreen(): Boolean {
        return shoppingCart.getItems(ITM).any { !it.product.isAvailable }
    }

    private fun buildCheckoutConflicts(): CommonConflictFoundException {
        val conflict = CheckoutConflicts(invalidAdvantagesProducts = emptyList(), noStockProducts = emptyList(), unavailableProducts = shoppingCart.getItems(if (FeatureFlippingConfig.isMarketplacev2Enabled()) ALL else ITM).filter {
            !it.product.isAvailable
        }.map {
            it.product.getIdProduct()
        })

        return if (FeatureFlippingConfig.isMarketplacev2Enabled())
            ShoppingCartConflictFoundException(synchronizedItems = FilledSynchronizedItems(ZonedDateTime.now(), emptyList(), null, null, false, 0.0, null, conflict = conflict), throwable = Throwable("build checkout conflicts"), errorBody = null, message = "build checkout conflicts")
        else ValidationShoppingCartConflictFoundException(DeliveryMethods(conflict = conflict), throwable = Throwable("build checkout conflicts"), errorBody = null, message = "build checkout conflicts")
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
        clearLiveData.postValue(shoppingCart.getItems(carType).toList())
        if (carType == ITM) {
            shoppingCart.clearItm()
        } else {
            shoppingCart.reinitDetailsPaniers()
            deleteListItems(items = shoppingCart.getItems(MKP).toList())
        }
    }

    fun clearShoppingCart(sellerId: String) {
        clearLiveData.postValue(shoppingCart.getItems(sellerId).toList())
        shoppingCart.clearSellerCart(sellerId)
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

    private fun conflictCheck(deliveries: Deliveries): Observable<Deliveries> {
        return if (shouldShowCheckoutConflictScreen()) {
            Observable.error(buildCheckoutConflicts())
        } else {
            Observable.just(deliveries)
        }
    }

    fun getDeliveriesObservable(isRetry: Boolean): Observable<Deliveries> {
        return (if (isRetry) {
            shoppingCart.retryStepOne()
        } else observeDeliveries()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread()))
                .flatMap { conflictCheck(it) }
    }


    interface Listener : ShoppingCartAnimationsListener


}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

abstract class BaseShoppingCartViewModel(override val shoppingCart: ShoppingCart, val locale: Locale, val userStoresManager: UserStoresManager, val deliveriesUseCase: GetDeliveriesUseCase, userSession: UserSession, tagContext: TagContext) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    fun observeDeliveries(): Observable<Deliveries> {
        return userStoresManager.getStoreOrError()
                .flatMapObservable { deliveriesUseCase.getDeliveries(it.id) }
                .map { validateCart(it) }
    }

    fun validateCart(deliveries: Deliveries, accessMode: AccessMode? = null): Deliveries {
        val deliveryMethods = deliveries.itmDeliveryMethods
        deliveryMethods?.let {
            checkPaymentOptions(it)
            val minAmount = it.deliveryMethods.values.minBy { it.minAmount }?.minAmount
                    ?: throw NoDeliveryOptionsException()
            if (minAmount > shoppingCart.totalPriceItm) {
                throw MinimumOrderAmountNotReachedException(PriceFormatter.format(locale, currency, minAmount))
            }
            if (accessMode != null) {
                if (it.deliveryMethods.containsKey(accessMode)) {
                    it.deliveryMethods[accessMode]?.minAmount?.let {
                        if (it > shoppingCart.totalPriceItm) {
                            throw MinModeOrderAmountException(PriceFormatter.format(locale, currency, it))
                        }
                    }
                }
            }
        }
        return deliveries
    }

    private fun checkPaymentOptions(deliveryMethods: DeliveryMethods) {
        val paymentsOptions = deliveryMethods.deliveryMethods.values.flatMap { it.paymentsList }
        if (paymentsOptions.all { it.type == ONLINE && it.isBlockingOrderAmount }) {
            paymentsOptions.maxBy {
                it.maxOrderAmount
            }?.maxOrderAmount?.let {
                if (shoppingCart.totalPriceItm > it && FeatureFlippingConfig.isMaxPaymentReachedEnabled()) throw StorePaimentOnlineOnlyMaxReachedException(PriceFormatter.format(locale, currency, it))
            }

        }

    }

    var uiCartBenefits: UiCartBenefits? = null

    var uiSellerCartBenefits: MutableMap<String, UiCartBenefits> = mutableMapOf()

    fun getCartSummary(carType: CartType): ShoppingCartSummary {
        return ShoppingCartSummary(when(carType){
                                       MKP -> shoppingCart.totalPriceMkp
                                       ITM -> shoppingCart.totalPriceItm
                                       ALL -> shoppingCart.getSnapShotCartTotalPrice()
                                   },
                                   when(carType){
                                       MKP -> shoppingCart.countUniqueMkp
                                       ITM -> shoppingCart.countUniqueItm
                                       ALL -> shoppingCart.getItems(ALL).count()
                                   },
                                   uiCartBenefits)
    }


    fun getCartSummary(sellerId: String): ShoppingCartSummary {
        val uiCartBenefits = uiSellerCartBenefits[sellerId]
        return ShoppingCartSummary(shoppingCart.getCartPrice(sellerId), shoppingCart.getItems(sellerId).size, uiCartBenefits)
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



