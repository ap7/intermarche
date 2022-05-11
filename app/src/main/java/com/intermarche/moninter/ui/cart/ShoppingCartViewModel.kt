package com.intermarche.moninter.ui.cart

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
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
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.recommendation.RecommendationScope.CART
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.ABTest
import com.intermarche.moninter.ui.cart.view.ShoppingCartView
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.Observables
import java.util.Locale
import kotlin.collections.set
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

@Suppress("LongParameterList", "TooManyFunctions")
class ShoppingCartViewModel(
    override val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile,
    userSession: UserSession,
    userStoresManager: UserStoresManager,
    getDeliveriesUseCase: GetDeliveriesUseCase,
    private val productCategoryRepository: ProductCategoryRepository,
    private val onlinePreferences: OnlinePreferences,
    private val androidResources: AndroidResources,
    tagContext: TagContext,
    private val recommendationUseCase: RecommendationUseCase,
    private val localPreferences: LocalPreferences,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase
) : BaseShoppingCartViewModel(
    shoppingCart = shoppingCart,
    userStoresManager = userStoresManager,
    deliveriesUseCase = getDeliveriesUseCase,
    locale = countryLocale,
    userSession = userSession,
    tagContext = tagContext
) {

    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state

    sealed class SingleEvent {
        object ToastOnlinePaymentOnly : SingleEvent()
        object ToastSubstitutionEnabled : SingleEvent()
        data class ToastAlmostFreeShipping(val remainingAmount: Double) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    var listener: Listener? = null
    var clearLiveData = MutableLiveData<List<Item>>()

    var deliveries: Deliveries? = null
    fun isPresentAlcoholProduct(): Boolean = shoppingCart.isPresentAlcoholProduct()

    fun syncCart(): Completable = userStoresManager.getStoreOrError().flatMapCompletable {
        if (it.eCommerceIsAvailable()) {
            shoppingCart.syncForCheckout()
                .doOnComplete { updateStateOnSyncCart() }
        } else {
            Completable.error(NotECommerceStoreException)
        }
    }

    private fun updateStateOnSyncCart() = viewModelScope.launch {
        if (shoppingCart.countUniqueMkp > 0) {
            _singleEvent.emit(SingleEvent.ToastOnlinePaymentOnly)
        } else freeShippingConditionUseCase.getAmountRemainingForFreeShipping()?.let {
            _singleEvent.emit(SingleEvent.ToastAlmostFreeShipping(it))
        } ?: if (shoppingCart.isCartSubtitutionAccepted() &&
            shouldShowAlertUserSubstitution()
        ) {
            _singleEvent.emit(SingleEvent.ToastSubstitutionEnabled)
        }
    }

    fun updateCartItmSubstition(accepts: Boolean) {
        shoppingCart.updateCartSubstitution(accepts)
    }

    fun observeShoppingCart(): Observable<Triple<Boolean, Boolean, List<ShoppingCartView.SellerCartViewData>>> {
        return Observables.combineLatest(
            shoppingCart.observeItemsCarts().distinctUntilChanged(),
            productCategoryRepository.observeUniverses(),
            observeStoreEcommerceStatus(),
            shoppingCart.observeSynchronizedItems(),
            observeCartAcceptsSubstitution()
        ) { sellerToItems, universes, eCommerceStatus, synchronizedItems, cartAcceptsSubstition ->
            val sellerCartDataList = mapToSellerCartViewData(
                synchronizedItems,
                sellerToItems,
                universes,
                cartAcceptsSubstition
            )

            _state.update { state ->
                state.copy(
                    exceededItems = shoppingCart.popExceededQuantities().ifEmpty {
                        state.exceededItems
                    },
                    totalProductsCount = shoppingCart.getTotalItemsCount(),
                    totalPrice = shoppingCart.getTotalCartsPrice(),
                    savings = sellerCartDataList.sumOf { it.uiBenefit?.totalDiscountSource ?: 0.0 },
                    cartsCount = shoppingCart.getSellerCount(),
                    showNewLayout = ABTest.isOptimCTACheckoutEnabled,
                    stockChangedItems = getStockChanged().ifEmpty { state.stockChangedItems }
                )
            }

            Triple(
                eCommerceStatus,
                (synchronizedItems as? FilledSynchronizedItems)?.isPresentAlcoholProduct ?: false,
                sellerCartDataList
            )
        }
    }

    private fun observeCartAcceptsSubstitution(): Observable<Boolean> {
        return shoppingCart.cartAcceptsSubstitionObservable()
            .distinctUntilChanged()
    }

    fun shouldShowAlertUserSubstitution(): Boolean {
        return localPreferences.getNumberOfShowSubstutionAlertUser() < NUMBER_OF_SUBSTITUTION_ALERT_TIMES_MAX
    }

    fun updateAlertUserSubstitutionTimesCount() {
        localPreferences.updateNumberOfShowSubstutionAlertUser()
    }

    fun getCartItemsRecommendable(): List<String> {
        return shoppingCart.getItems(ITM).mapNotNull { it.product.itemId }
    }

    @Suppress("LongMethod")
    private fun mapToSellerCartViewData(
        synchronizedItems: SynchronizedItems,
        sellerToItems: MutableMap<CartSeller, List<Item>>,
        universes: List<ProductCategory>,
        cartAcceptsSubstition: Boolean
    ): List<ShoppingCartView.SellerCartViewData> {
        val res = mutableListOf<ShoppingCartView.SellerCartViewData>()

        // Manage general Cart valorisation
        totalCartValorization = shoppingCart.lastGlobalCartValorisation

        // Manage every seller cart
        sellerToItems.forEach { entry ->
            val cart = (synchronizedItems as? FilledSynchronizedItems)?.carts
                ?.find { entry.key.id == it.seller?.id }

            val uiBenefits = cart?.valorization?.let { valorization ->
                getBenefitsFromStatus(
                    Optional(
                        PreOrderStatus(
                            if (userProfile.getAccount()?.isPro == true) null
                            else valorization.totalLoyaltyCardBenefit,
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

            val sellerName = if (entry.key.id == ITM_SELLER_ID)
                ITM_SELLER_NAME
            else
                entry.key.name ?: entry.key.id

            val sellerCartUIData = ShoppingCartView.SellerCartViewData(
                entry.key.id,
                sellerName,
                entry.value.toUiCartV2(
                    sellerName,
                    locale,
                    currency,
                    androidResources,
                    cart?.valorization?.totalDiscount ?: 0.0,
                    cart?.amount ?: shoppingCart.getCartPrice(entry.key.id),
                    cartAcceptsSubstition
                ),
                universes,
                uiBenefits,
                animations
            )

            if (entry.key.id == ITM_SELLER_ID) {
                res.add(0, sellerCartUIData)
            } else {
                res.add(sellerCartUIData)
            }
        }

        return res
    }

    fun deleteUnavailableItems(
        onDeleted: (List<Pair<Product, Int>>) -> Unit,
        onDeletedFail: () -> Unit
    ) {
        _state.update { it.copy(loading = true) }

        val unAvailable = shoppingCart.getItems(ITM).filter { !it.product.isAvailable }
        val undoRemove = unAvailable
            .map {
                Pair(it.product, it.quantityIncrementCount)
            }
        deleteListItems(
            items = unAvailable,
            observer = object : CompletableObserver {
                override fun onComplete() {
                    _state.update { it.copy(loading = false) }
                    onDeleted(undoRemove)
                }

                override fun onSubscribe(d: Disposable) {
                }

                override fun onError(e: Throwable) {
                    Timber.e(e)
                    _state.update { it.copy(loading = false) }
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
            invalidAdvantagesProducts = emptyList(), noStockProducts = emptyList(),
            unavailableProducts = shoppingCart.getItems(ALL).filter {
                !it.product.isAvailable
            }.map {
                it.product.getIdProduct()
            }
        )

        return ShoppingCartConflictFoundException(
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
    }

    private fun getBenefitsFromStatus(optPreOrder: Optional<PreOrderStatus>): UiCartBenefits? {
        if (optPreOrder.isPresent) {
            val preOrderStatus = optPreOrder.get()
            return preOrderStatus.toUiCartBenefits(locale, currency, userProfile.hasLoyaltyCard())
        }
        return null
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

    private fun getStockChanged(): List<Item> {
        val productIds = onlinePreferences.getStockChanged()
        if (productIds.isEmpty()) return emptyList()
        return productIds.mapNotNull { ean13 ->
            shoppingCart[ean13]
        }
    }

    fun onExceededItemsViewed() {
        _state.update { it.copy(exceededItems = null) }
    }

    fun onStockChangedViewed() {
        _state.update { it.copy(stockChangedItems = null) }
    }

    fun onUnavailableServicePromoItemsViewed() {
        _state.update { it.copy(unavailableServicePromoItems = null) }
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
            .doOnSubscribe { startLoading() }
            .doFinally { stopLoading() }
    }

    fun getCartRecommendation(): Single<List<Product>> {
        return Single.fromCallable {
            getCartItemsRecommendable()
        }.flatMap {
            if (it.isNotEmpty()) {
                recommendationUseCase.getRecommendationByProduct(
                    it,
                    CART,
                    DidomiFeatureFlipping.contentPersonalizedEnabled
                )
            } else Single.just(emptyList())
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .onErrorReturn { emptyList() }
    }

    fun saveStartCheckoutTime() {
        userProfile.saveTimeStartTunnel(System.currentTimeMillis())
    }

    fun startLoading() {
        _state.update { it.copy(loading = true) }
    }

    fun stopLoading() {
        _state.update { it.copy(loading = false) }
    }

    fun setRecommendationFooterAction(recommendationScreen: Boolean) {
        _state.update {
            it.copy(
                footerActionLabel = if (recommendationScreen)
                    R.string.cart_recommendation_cta
                else R.string.next
            )
        }
    }

    fun onServicePromoUnavailable(servicePromoUnavailable: List<String>?) {
        servicePromoUnavailable?.let { itemIds ->
            _state.update {
                it.copy(
                    unavailableServicePromoItems = shoppingCart.getItems(ITM)
                        .filter { it.product.itemId in itemIds }
                )
            }
        }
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
            totalCartValorization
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
