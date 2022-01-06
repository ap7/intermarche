package com.intermarche.moninter.ui.cart

import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.PreOrderStatus
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.recommendation.RecommendationScope.CART
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.FourUple
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.SixUple
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.Observables
import java.util.Locale
import kotlin.collections.set
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class ShoppingCartViewModel(
    override val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile,
    userSession: UserSession,
    userStoresManager: UserStoresManager,
    locale: Locale,
    getDeliveriesUseCase: GetDeliveriesUseCase,
    private val productCategoryRepository: ProductCategoryRepository,
    private val onlinePreferences: OnlinePreferences,
    private val androidResources: AndroidResources,
    tagContext: TagContext,
    private val recommendationUseCase: RecommendationUseCase,
    private val localPreferences: LocalPreferences
) : BaseShoppingCartViewModel(
    shoppingCart = shoppingCart,
    userStoresManager = userStoresManager,
    deliveriesUseCase = getDeliveriesUseCase,
    locale = locale,
    userSession = userSession,
    tagContext = tagContext
) {

    data class State(
        val exceededItems: List<Product> = emptyList(),
        val totalProductsCount: Int = 0,
        val totalPrice: Double = 0.0,
        val savings: Double? = null
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    var listener: Listener? = null
    var clearLiveData = MutableLiveData<List<Item>>()

    private val _snackBarInfoStat: MutableLiveData<SNACK_BAR_INFO_CART> = MutableLiveData()
    val snackBarInfoStat: MutableLiveData<SNACK_BAR_INFO_CART> = _snackBarInfoStat

    var deliveries: Deliveries? = null
    fun isPresentAlcoholProduct(): Boolean = shoppingCart.isPresentAlcoholProduct()

    fun syncCart(): Completable = userStoresManager.getStoreOrError().flatMapCompletable {
        if (it.eCommerceIsAvailable()) {
            shoppingCart.syncForCheckout()
                .doOnComplete {
                    _state.value = _state.value.copy(
                        exceededItems = shoppingCart.popExceededQuantities(),
                        totalProductsCount = shoppingCart.getTotalItemsCount(),
                        totalPrice = shoppingCart.getTotalCartsPrice(),
                        savings = shoppingCart.lastGlobalCartValorisationV2?.totalDiscount
                    )
                }
        } else {
            Completable.error(NotECommerceStoreException)
        }
    }

    fun observeShoppingCart(carType: CartType = ITM): Observable<SixUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?, Boolean>> {
        return Observables.combineLatest(
            shoppingCart.observeItems(cartType = carType).distinctUntilChanged(),
            productCategoryRepository.observeUniverses(),
            observeStoreEcommerceStatus(),
            shoppingCart.alcoholPresentObservable().distinctUntilChanged()
        ) { items, universes, eCommerceStatus, isAlcoholPresent ->
            mapToCartUi(
                items,
                universes,
                eCommerceStatus,
                if (carType == ITM) shoppingCart.lastValorisationITM else shoppingCart.lastValorisationMKP,
                carType,
                isAlcoholPresent
            )
        }
    }

    fun updateCartItmSubstition(accepts: Boolean) {
        shoppingCart.updateCartSubstitution(accepts)
    }

    private fun mapToCartUi(
        items: Collection<Item>,
        universes: List<ProductCategory>,
        eCommerceStatus: Boolean,
        preOrderStatus: Optional<PreOrderStatus>,
        carType: CartType,
        isAlcoholPresent: Boolean
    ):
        SixUple<UiCart, List<ProductCategory>, Boolean, UiCartBenefits?, ShoppingCartAnimationsViewModel?, Boolean> {
        uiCartBenefits = getBenefitsFromStatus(preOrderStatus)
        val animationsList: MutableList<ShopAnimation> = mutableListOf()
        val preOrderStatusAnimations = preOrderStatus.value?.animations
        val jackpotAnimations = preOrderStatus.value?.animations?.filter {
            it.isJackpotGame
        }
        val regularAnimations = preOrderStatus.value?.animations?.filter { !it.isJackpotGame }
        if (!jackpotAnimations.isNullOrEmpty()) {
            jackpotAnimations?.forEach { shopAnimation ->
                val consentChecked =
                    onlinePreferences.isAnimationConsentAccepted(animationId = shopAnimation.id)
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

        val animations = ShoppingCartAnimationsViewModel(
            animationsList,
            object : ShoppingCartAnimationsListener {
                override fun onJackpotChecked(checked: Boolean, animation: ShopAnimation) {
                    Timber.e("onJackpotChecked viewModel $checked")
                    onlinePreferences.saveConsentAnimation(
                        animationId = animation.id,
                        accepted = checked
                    )
                    listener?.onJackpotChecked(checked, animation)
                }

                override fun onGotoShop(shopId: String) {
                    listener?.onGotoShop(shopId)
                }

                override fun onGotoUrl(url: String) {
                    listener?.onGotoUrl(url)
                }
            }
        )

        return SixUple(
            items.toUiCart(
                locale,
                currency,
                androidResources,
                totalPrice = if (carType == ITM) shoppingCart.totalPriceItm else shoppingCart.totalPriceMkp,
                isUserSignedIn = isUserSignedIn
            ),
            universes,
            eCommerceStatus,
            uiCartBenefits,
            animations,
            isAlcoholPresent
        )
    }

    fun observeShoppingCartV2(): Observable<Triple<Boolean, Boolean, Map<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>>>> {
        return Observables.combineLatest(
            shoppingCart.observeItemsCarts().distinctUntilChanged(),
            productCategoryRepository.observeUniverses(),
            observeStoreEcommerceStatus(),
            shoppingCart.observeSynchronizedItems(),
            observeCartAcceptsSubstitution(),
        ) { sellerToItems, universes, eCommerceStatus, synchronizedItems, cartAcceptsSubstitionOptionel ->

            Triple(
                eCommerceStatus,
                (synchronizedItems as? FilledSynchronizedItems)?.isPresentAlcoholProduct ?: false,
                mapToCartUiV2(
                    synchronizedItems,
                    sellerToItems,
                    universes,
                    cartAcceptsSubstitionOptionel
                )
            )
        }
    }

    private fun observeCartAcceptsSubstitution(): Observable<Optional<Boolean>> {
        return shoppingCart.cartAcceptsSubstitionObservable()
            .distinctUntilChanged()
    }

    private fun observeIsOnlyOnlinePayment(): Observable<Boolean> {
        return shoppingCart.observeItemsCarts()
            .map {
                shoppingCart.countUniqueMkp > 0
            }
    }

    fun observeSnackBarState(): Disposable {
        return Observables.combineLatest(
            observeIsOnlyOnlinePayment(),
            observeCartAcceptsSubstitution()
        ).observeOn(ItmSchedulers.mainThread())
            .subscribe({
                val isOnlyOnlinePayment = it.first
                val isCartAcceptsSubstitution = it.second.safeGet()
                if (isOnlyOnlinePayment) {
                    _snackBarInfoStat.value = SNACK_BAR_INFO_CART.ONLINE_PAYMENT_ONLY
                } else {
                    if (isCartAcceptsSubstitution == true && shouldShowAlertUserSubstitution()) {
                        _snackBarInfoStat.value = SNACK_BAR_INFO_CART.SUBSTITUION_DEFAULT_ENABLED
                    } else {
                        _snackBarInfoStat.value = null
                    }
                }
            }, {
            })
    }

    fun shouldShowAlertUserSubstitution(): Boolean {
        return localPreferences.getNumberOfShowSubstutionAlertUser() < NUMBER_OF_SUBSTITUTION_ALERT_TIMES_MAX
    }

    fun updateAlertUserSubstitutionTimesCount() {
        localPreferences.updateNumberOfShowSubstutionAlertUser()
    }

    fun getCartItemsRecommendable(): List<String> {
        return shoppingCart.getItems(ALL).mapNotNull { it.product.itemId }
    }

    private fun mapToCartUiV2(
        synchronizedItems: SynchronizedItems,
        sellerToItems: MutableMap<CartSeller, List<Item>>,
        universes: List<ProductCategory>,
        cartAcceptsSubstitionOptionel: Optional<Boolean>
    ):
        Map<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>> {
        val map =
            HashMap<String, FourUple<UiCartV2, List<ProductCategory>, UiCartBenefits?, ShoppingCartAnimationsViewModel?>>()

        // Manage general Cart valorisation
        totalCartValorization = shoppingCart.lastGlobalCartValorisationV2

        // Manage every seller cart
        sellerToItems.forEach { entry ->
            val cart = (synchronizedItems as? FilledSynchronizedItems)?.carts
                ?.find { entry.key.id == it.seller?.id }

            val uiBenefits = cart?.valorization?.let { valorization ->
                getBenefitsFromStatus(
                    Optional(
                        PreOrderStatus(
                            valorization.totalLoyaltyCardBenefit,
                            valorization.totalDiscount,
                            cart.animations,
                            valorization.collectors ?: emptyList()
                        )
                    )
                )
            }?.also { uiCartBenefits ->
                uiSellerCartBenefits[entry.key.id] = uiCartBenefits
            }

            val animationsList: MutableList<ShopAnimation> = mutableListOf()
            val jackpotAnimations = cart?.animations?.filter { it.isJackpotGame }
            val regularAnimations = cart?.animations?.filter { !it.isJackpotGame }
            if (!jackpotAnimations.isNullOrEmpty()) {
                jackpotAnimations?.forEach { shopAnimation ->
                    val consentChecked =
                        onlinePreferences.isAnimationConsentAccepted(animationId = shopAnimation.id)
                    shopAnimation.consentChecked = consentChecked
                    animationsList.add(shopAnimation)
                }
                regularAnimations?.map {
                    animationsList.add(it)
                }
            } else {
                cart?.animations?.map {
                    animationsList.add(it)
                }
            }

            val animations = ShoppingCartAnimationsViewModel(
                animationsList,
                object : ShoppingCartAnimationsListener {
                    override fun onJackpotChecked(checked: Boolean, animation: ShopAnimation) {
                        Timber.e("onJackpotChecked viewModel $checked")
                        onlinePreferences.saveConsentAnimation(
                            animationId = animation.id,
                            accepted = checked
                        )
                        listener?.onJackpotChecked(checked, animation)
                    }

                    override fun onGotoShop(shopId: String) {
                        listener?.onGotoShop(shopId)
                    }

                    override fun onGotoUrl(url: String) {
                        listener?.onGotoUrl(url)
                    }
                }
            )

            map[entry.key.id] = FourUple(
                entry.value.toUiCartV2(
                    entry.key.name ?: entry.key.id,
                    locale,
                    currency,
                    androidResources,
                    cart?.valorization?.totalDiscount ?: 0.0,
                    cart?.amount ?: shoppingCart.getCartPrice(entry.key.id),
                    isUserSignedIn,
                    cartAcceptsSubstitionOptionel
                ),
                universes,
                uiBenefits,
                animations
            )
        }

        return map
    }

    fun deleteUnavailableItems(
        onDeleted: (List<Pair<Product, Int>>) -> Unit,
        onDeletedFail: () -> Unit
    ) {
        val unAvailable = shoppingCart.getItems(ITM).filter { !it.product.isAvailable }
        val undoRemove = unAvailable
            .map {
                Pair(it.product, it.quantityIncrementCount)
            }
        deleteListItems(
            items = unAvailable,
            observer = object : CompletableObserver {
                override fun onComplete() {
                    onDeleted(undoRemove)
                }

                override fun onSubscribe(d: Disposable) {
                }

                override fun onError(e: Throwable) {
                    Timber.e(e)
                    onDeletedFail()
                }
            }
        )
    }

    private fun deleteListItems(items: List<Item>, observer: CompletableObserver? = null) {
        shoppingCart.delete(items, observer)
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
        val conflict = CheckoutConflicts(
            invalidAdvantagesProducts = emptyList(),
            noStockProducts = emptyList(),
            unavailableProducts = shoppingCart.getItems(if (FeatureFlippingConfig.isMkpV2Enabled()) ALL else ITM)
                .filter {
                    !it.product.isAvailable
                }.map {
                    it.product.getIdProduct()
                }
        )

        return if (FeatureFlippingConfig.isMkpV2Enabled())
            ShoppingCartConflictFoundException(
                synchronizedItems = FilledSynchronizedItems(
                    ZonedDateTime.now(),
                    emptyList(),
                    null,
                    null,
                    false,
                    0.0,
                    null,
                    conflict = conflict
                ),
                errorBody = null,
                throwable = Throwable("build checkout conflicts"),
                message = "build checkout conflicts"
            )
        else ValidationShoppingCartConflictFoundException(
            DeliveryMethods(conflict = conflict),
            throwable = Throwable("build checkout conflicts"),
            errorBody = null,
            message = "build checkout conflicts"
        )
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

    fun clearShoppingCart(sellerId: String): Completable {
        clearLiveData.postValue(shoppingCart.getItems(sellerId).toList())
        return shoppingCart.clearSellerCart(sellerId)
    }

    fun addOrUpdateComment(product: Product, comment: String) {
        shoppingCart.addOrUpdateComment(product = product, comment = comment)
    }

    fun updateValorizationNeeds(needsValorization: Boolean) {
        shoppingCart.updateValorizationNeed(needsValorization)
    }

    val isUserSignedIn: Boolean
        get() = userSession.isSignedIn()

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

    fun onExceededItemsViewed() {
        _state.value = _state.value.copy(exceededItems = emptyList())
    }

    private fun conflictCheck(deliveries: Deliveries): Observable<Deliveries> {
        return if (shouldShowCheckoutConflictScreen()) {
            Observable.error(buildCheckoutConflicts())
        } else {
            Observable.just(deliveries)
        }
    }

    fun getDeliveriesObservable(isRetry: Boolean): Observable<Deliveries> {
        return shoppingCart.isStillEventsToProcess()
            .flatMap {
                if (isRetry || it) deliveriesUseCase.retryStepOne() else observeDeliveries()
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .flatMapObservable { conflictCheck(it) }
            .map {
                deliveries = it
                it
            }
    }

    fun getCartRecommendation(): Single<List<Product>> {
        return recommendationUseCase.getRecommendationByProduct(
            getCartItemsRecommendable(),
            CART,
            DidomiFeatureFlipping.contentPersonalizedEnabled
        )
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .onErrorReturn { emptyList() }
    }

    fun saveStartCheckoutTime() {
        userProfile.saveTimeStartTunnel(System.currentTimeMillis())
    }

    interface Listener : ShoppingCartAnimationsListener
}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

abstract class BaseShoppingCartViewModel(
    override val shoppingCart: ShoppingCart,
    val locale: Locale,
    val userStoresManager: UserStoresManager,
    val deliveriesUseCase: GetDeliveriesUseCase,
    userSession: UserSession,
    tagContext: TagContext
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    fun observeDeliveries(): Single<Deliveries> {
        return userStoresManager.getStoreOrError()
            .flatMap { deliveriesUseCase.getDeliveries(it.id) }
    }

    var uiCartBenefits: UiCartBenefits? = null
    var totalCartValorization: PreOrderStatus? = null

    var uiSellerCartBenefits: MutableMap<String, UiCartBenefits> = mutableMapOf()

    fun getCartSummary(carType: CartType): ShoppingCartSummary {
        return ShoppingCartSummary(
            when (carType) {
                MKP -> shoppingCart.totalPriceMkp
                ITM -> shoppingCart.totalPriceItm
                ALL -> shoppingCart.getSnapShotCartTotalPrice()
            },
            when (carType) {
                MKP -> shoppingCart.countUniqueMkp
                ITM -> shoppingCart.countUniqueItm
                ALL -> shoppingCart.getItems(ALL).count()
            },
            if (FeatureFlippingConfig.isMkpV2Enabled()) totalCartValorization else shoppingCart.lastValorisationITM.get()
        )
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

const val NUMBER_OF_SUBSTITUTION_ALERT_TIMES_MAX = 3

enum class SNACK_BAR_INFO_CART {
    ONLINE_PAYMENT_ONLY, SUBSTITUION_DEFAULT_ENABLED
}
