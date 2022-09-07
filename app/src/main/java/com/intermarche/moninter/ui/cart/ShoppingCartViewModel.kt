package com.intermarche.moninter.ui.cart

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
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
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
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
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.htmlRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.shared.entities.DialogUIState
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.Observables
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

@Suppress("LongParameterList", "TooManyFunctions")
class ShoppingCartViewModel(
    shoppingCart: ShoppingCart,
    private val userProfile: UserProfile,
    userSession: UserSession,
    userStoresManager: UserStoresManager,
    getDeliveriesUseCase: GetDeliveriesUseCase,
    private val productCategoryRepository: ProductCategoryRepository,
    private val onlinePreferences: OnlinePreferences,
    private val recommendationUseCase: RecommendationUseCase,
    private val localPreferences: LocalPreferences,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseShoppingCartViewModel(
    shoppingCart = shoppingCart,
    userStoresManager = userStoresManager,
    deliveriesUseCase = getDeliveriesUseCase,
    locale = countryLocale,
    userSession = userSession
) {

    private val _state = MutableStateFlow(
        ShoppingCartUiState(
            footerUiState = CheckoutFooterUiState(actionLabelRes = R.string.validate)
        )
    )
    val state: StateFlow<ShoppingCartUiState> = _state

    sealed class SingleEvent {
        object ToastOnlinePaymentOnly : SingleEvent()
        object ToastSubstitutionEnabled : SingleEvent()
        data class ToastAlmostFreeShipping(val remainingAmount: Double) : SingleEvent()
        data class ToastCommonError(val throwable: Throwable) : SingleEvent()
        object GoToStoreLocator : SingleEvent()
        object GoToProductUniverses : SingleEvent()
        object GoToFavourite : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    var listener: Listener? = null
    var clearLiveData = MutableLiveData<List<Item>>()

    var deliveries: Deliveries? = null

    private val commercialGameIds = mutableSetOf<Int>()

    fun isPresentAlcoholProduct(): Boolean = shoppingCart.isPresentAlcoholProduct()

    fun syncCart(): Completable {
        _state.update { it.copy(isRefreshing = true) }

        return userStoresManager.getStoreOrError().flatMapCompletable {
            if (it.eCommerceIsAvailable()) {
                shoppingCart.syncBlocking()
                    .doOnComplete {
                        updateStateOnSyncCart()
                    }.doFinally {
                        _state.update { it.copy(isRefreshing = false) }
                    }
            } else {
                _state.update { it.copy(isRefreshing = false) }
                Completable.error(NotECommerceStoreException)
            }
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

    fun observeShoppingCart(): Observable<Pair<Boolean, Boolean>> {
        return Observables.combineLatest(
            shoppingCart.observeItemsCarts().distinctUntilChanged(),
            productCategoryRepository.observeUniverses(),
            observeStoreEcommerceStatus(),
            shoppingCart.observeSynchronizedItems(),
            observeCartAcceptsSubstitution()
        ) { sellerToItems, universes, eCommerceStatus, synchronizedItems, cartAcceptsSubstition ->
            mapToUiState(
                sellerToItems,
                universes,
                eCommerceStatus,
                synchronizedItems,
                cartAcceptsSubstition,
            )

            Pair(
                eCommerceStatus,
                (synchronizedItems as? FilledSynchronizedItems)?.isPresentAlcoholProduct ?: false,
            )
        }
    }

    @Suppress("ComplexCondition")
    private fun mapToUiState(
        sellerToItems: MutableMap<CartSeller, List<Item>>,
        universes: List<ProductCategory>,
        eCommerceStatus: Boolean,
        synchronizedItems: SynchronizedItems,
        cartAcceptsSubstitution: Boolean,
    ) {
        val sellers = sellerToItems.keys.toMutableList()
        sellers.find { it.id == ITM_SELLER_ID }?.let {
            sellers.remove(it)
            sellers.add(0, it)
        }

        val filledCart = (synchronizedItems as? FilledSynchronizedItems)
        var dataNotReady = false
        val animationsViewModel = filledCart?.let { filledShoppingCart ->
            mapAnimations(filledShoppingCart).takeIf { it.hasAnimations }
        }

        val carts = sellers.mapIndexedNotNull { index, seller ->
            val items = sellerToItems[seller]
            val cart = filledCart?.carts?.find { seller.id == it.seller?.id }
            if (items != null && (cart != null || _state.value.carts.isEmpty())) {
                mapCartUiState(
                    seller = seller,
                    items = items,
                    universes = universes,
                    cart = cart,
                    cartAcceptsSubstitution = cartAcceptsSubstitution,
                    cartNumber = index + 1,
                    cartsCount = sellerToItems.size
                )
            } else {
                dataNotReady = true
                null
            }
        }

        val (emptyState, screenName) = mapEmptyState(eCommerceStatus, carts.isEmpty(), dataNotReady)

        val balance = shoppingCart.getTotalCartsPrice()
        val savings = filledCart?.carts?.sumOf { it.valorization?.totalDiscount ?: 0.0 } ?: 0.0

        _state.update { s ->
            s.copy(
                exceededItems = shoppingCart.popExceededQuantities().ifEmpty {
                    s.exceededItems
                },
                emptyState = emptyState,
                footerUiState = s.footerUiState.copy(
                    itemsCount = shoppingCart.getTotalItemsCount(),
                    balance = balance,
                    savings = - savings,
                    total = balance + savings,
                ),
                cartsCount = shoppingCart.getSellerCount(),
                stockChangedItems = getStockChanged().ifEmpty { s.stockChangedItems },
                carts = if (dataNotReady) s.carts else carts,
                animationsViewModel = if (dataNotReady) s.animationsViewModel else animationsViewModel,
                isAlcoholPresent = (
                    synchronizedItems as? FilledSynchronizedItems
                    )?.isPresentAlcoholProduct ?: false,
                eCommerceAvailable = eCommerceStatus,
                isUserConnected = isUserSignedIn,
                tagScreenName = screenName
            )
        }
    }

    private fun mapCartUiState(
        seller: CartSeller,
        items: List<Item>,
        universes: List<ProductCategory>,
        cart: SynchronizedItems.Cart?,
        cartAcceptsSubstitution: Boolean,
        cartNumber: Int,
        cartsCount: Int
    ): CartUiState {
        val price = cart?.amount ?: shoppingCart.getCartPrice(seller.id)
        val sellerName = seller.name ?: ""

        return items.partition { it.product.isAvailable }.let { (available, notAvailable) ->
            val itemsByUniverseId = available.groupBy { it.product.universeId }
            val uncategorizedItems = mutableListOf<Item>()
            val itemsByCategory = itemsByUniverseId.mapNotNull { (universeId, items) ->
                universes.find { it.id == universeId }?.let {
                    it to items
                } ?: run {
                    uncategorizedItems.addAll(items)
                    null
                }
            }.let {
                if (uncategorizedItems.isNotEmpty()) it + (uncategorized to uncategorizedItems)
                else it
            }

            val previous = _state.value.carts
                .find { cartUiState -> cartUiState.sellerId == seller.id }
            CartUiState(
                sellerId = seller.id,
                cartHeaderUiState = mapCartHeader(
                    sellerId = seller.id,
                    sellerName = sellerName,
                    cart = cart,
                    items = items,
                    price = price,
                    cartNumber = cartNumber,
                    cartsCount = cartsCount
                ),
                uiBenefit = cart?.let { mapBenefits(it) } ?: previous?.uiBenefit,
                userAcceptsGlobalSubstitution = if (seller.id == ITM_SELLER_ID)
                    cartAcceptsSubstitution else null,
                itemsByUniverse = itemsByCategory,
                unavailableItems = notAvailable.ifEmpty { null },
                unavailableItemsExpanded = if (notAvailable.size == 1) true
                else previous?.unavailableItemsExpanded ?: false,
                onClickExpandUnvailableItems = ::onClickExpandUnvailableItems
            )
        }
    }

    private fun mapCartHeader(
        sellerId: String,
        sellerName: String,
        cart: SynchronizedItems.Cart?,
        items: List<Item>,
        price: Double,
        cartNumber: Int,
        cartsCount: Int
    ): CartHeaderUiState {
        val remainingAmountForFreeDelivery = cart?.mkpStandardFreeDeliveryThresholdAmount?.let {
            (it - price).takeIf { remaining -> remaining > 0 }
        }
        return CartHeaderUiState(
            sellerId = sellerId,
            sellerName = sellerName,
            price = PriceFormatter.format(price = price),
            cartsIndex = if (cartsCount > 1)
                stringRes(R.string.op_cart_header_cart_number, cartNumber, cartsCount)
            else null,
            productsCount = items.size,
            remainingAmountForFreeDelivery = remainingAmountForFreeDelivery?.let {
                htmlRes(
                    R.string.shopping_cart_header_mkp_free_shipping_threshold,
                    PriceFormatter.format(price = it),
                    sellerName
                )
            },
            onClickClearCart = ::onClearCart,
            onClickRemaingAmountForFreeDelivery = ::onClickRemainingAmountForFreeDelivery
        )
    }

    private fun mapEmptyState(
        eCommerceStatus: Boolean,
        isCartsEmpty: Boolean,
        isDataNotReady: Boolean
    ): Pair<EmptyStateModel?, String?> {
        return when {
            !eCommerceStatus -> {
                EmptyStateModel(
                    titleRes = R.string.shopping_cart_no_ecommerce_title,
                    descRes = R.string.shopping_cart_no_ecommerce_message,
                    imageRef = R.drawable.img_cart,
                    primaryActionLabelRes = R.string.shopping_cart_no_ecommerce_action_label,
                    primaryAction = {
                        viewModelScope.launch {
                            _singleEvent.emit(SingleEvent.GoToStoreLocator)
                        }
                    }
                ) to TagManager.SCREEN_CART_NO_ECOM
            }
            isCartsEmpty && !isDataNotReady -> {
                EmptyStateModel(
                    titleRes = R.string.shopping_cart_empty_title,
                    descRes = if (isUserSignedIn) R.string.shopping_cart_empty_message
                    else R.string.shopping_cart_not_connected_empty_message,
                    primaryActionLabelRes = if (isUserSignedIn)
                        R.string.shopping_cart_empty_action_label
                    else R.string.shopping_cart_empty_not_connected_action_label,
                    imageRef = R.drawable.img_cart,
                    primaryAction = {
                        viewModelScope.launch {
                            _singleEvent.emit(
                                if (isUserSignedIn) SingleEvent.GoToFavourite
                                else SingleEvent.GoToProductUniverses
                            )
                        }
                    }
                ) to TagManager.SCREEN_CART_EMPTY
            }
            !isDataNotReady -> {
                null to TagManager.SCREEN_CART
            }
            else -> null to null
        }
    }

    fun resetUnavailableItemsExpanded() = viewModelScope.launch(Dispatchers.IO) {
        _state.update { s ->
            s.copy(
                carts = s.carts.map {
                    it.copy(
                        unavailableItemsExpanded = it.unavailableItems?.size == 1
                    )
                }
            )
        }
    }

    private fun dismissDialog() {
        _state.update { it.copy(dialogState = null) }
    }

    private fun onClearCart(sellerId: String, sellerName: String?) {
        tagManager.tagScreenView(ShoppingCartActivity.CLEAR_CART_DIALOG_SCREEN_TAG)
        _state.update {
            it.copy(
                dialogState = DialogUIState(
                    onDismissRequest = ::dismissDialog,
                    titleResData = stringRes(R.string.clear_cart_dialog_title, sellerName ?: ""),
                    messageRes = R.string.op_shopping_cart_dialog_empty_message,
                    iconRes = R.drawable.img_delete,
                    primaryActionLabelRes = R.string.shopping_cart_dialog_empty_action_delete,
                    primaryAction = {
                        viewModelScope.launch(backgroundDispatcher) {
                            dismissDialog()
                            kotlin.runCatching { clearShoppingCart(sellerId).await() }
                                .onFailure {
                                    Timber.e(it)
                                    _singleEvent.emit(SingleEvent.ToastCommonError(it))
                                }
                        }
                    },
                    secondaryActionLabelRes = R.string.cancel,
                    secondaryAction = ::dismissDialog
                )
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

    private fun onClickRemainingAmountForFreeDelivery() {
        _state.update {
            it.copy(
                dialogState = DialogUIState(
                    onDismissRequest = ::dismissDialog,
                    titleRes = R.string.shopping_cart_mkp_free_shopping_dialog_title,
                    messageRes = R.string.shopping_cart_mkp_free_shopping_dialog_message,
                    primaryActionLabelRes = R.string.understood,
                    primaryAction = ::dismissDialog
                )
            )
        }
    }

    private fun onClickExpandUnvailableItems(expanded: Boolean, sellerId: String) {
        _state.update { uiState ->
            uiState.copy(
                carts = uiState.carts.map { cartUiState ->
                    if (cartUiState.sellerId == sellerId) {
                        cartUiState.copy(unavailableItemsExpanded = expanded)
                    } else cartUiState
                }
            )
        }
    }

    private fun mapBenefits(cart: SynchronizedItems.Cart): UiCartBenefits? {
        val loyalty = if (userProfile.getAccount()?.isPro == true) null
        else cart.valorization?.totalLoyaltyCardBenefit

        return cart.valorization?.let { valorization ->
            if (
                valorization.totalDiscount == null &&
                loyalty == null &&
                valorization.collectors.isNullOrEmpty()
            ) null else UiCartBenefits(
                totalLoyaltyCardBenefit = loyalty?.let {
                    PriceFormatter.format(price = it, round = true)
                },
                totalDiscount = valorization.totalDiscount?.let {
                    PriceFormatter.format(price = it, round = true)
                },
                userHasLoyaltyCard = userProfile.hasLoyaltyCard(),
                totalDiscountSource = valorization.totalDiscount,
                collectors = valorization.collectors
            )
        }
    }

    private fun mapAnimations(synchronizedItems: FilledSynchronizedItems): ShoppingCartAnimationsViewModel {
        val animationsList: MutableList<ShopAnimation> = mutableListOf()
        val jackpotAnimations = synchronizedItems.animations?.filter { it.isJackpotGame }
        val regularAnimations = synchronizedItems.animations?.filter { !it.isJackpotGame }
        if (!jackpotAnimations.isNullOrEmpty()) {
            jackpotAnimations?.forEach { shopAnimation ->
                val consentChecked =
                    onlinePreferences.isAnimationConsentAccepted(animationId = shopAnimation.id)
                shopAnimation.consentChecked = consentChecked
                setCommercialGameIdConsent(shopAnimation.id, consentChecked)
                animationsList.add(shopAnimation)
            }
            regularAnimations?.map {
                animationsList.add(it)
            }
        } else {
            synchronizedItems.animations?.map {
                animationsList.add(it)
            }
        }

        val animations = ShoppingCartAnimationsViewModel(
            animationsList,
            object : ShoppingCartAnimationsListener {
                override fun onJackpotChecked(checked: Boolean, animation: ShopAnimation) {
                    Timber.e("onJackpotChecked viewModel $checked")
                    setCommercialGameIdConsent(animation.id, checked)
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

        return animations
    }

    fun deleteUnavailableItems(
        onDeleted: (List<Pair<Product, Int>>) -> Unit,
        onDeletedFail: () -> Unit
    ) {
        setLoading(true)

        val unAvailable = shoppingCart.getItems(ITM).filter { !it.product.isAvailable }
        val undoRemove = unAvailable
            .map {
                Pair(it.product, it.quantityIncrementCount)
            }
        deleteListItems(
            items = unAvailable,
            observer = object : CompletableObserver {
                override fun onComplete() {
                    setLoading(false)
                    onDeleted(undoRemove)
                }

                override fun onSubscribe(d: Disposable) = Unit

                override fun onError(e: Throwable) {
                    Timber.e(e)
                    setLoading(false)
                    onDeletedFail()
                }
            }
        )
    }

    private fun deleteListItems(items: List<Item>, observer: CompletableObserver? = null) {
        shoppingCart.delete(items, observer)
    }

    fun getItmItems(): List<ShoppingCart.Item> {
        return shoppingCart.getItems(CartType.ITM).toList()
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) =
        viewModelScope.launch(backgroundDispatcher) {
            quantityUpdateUseCase.addAllToCartNoSync(productsQuantity)
            syncCart().onErrorComplete().await()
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

    fun clearShoppingCart(sellerId: String): Completable {
        clearLiveData.postValue(shoppingCart.getItems(sellerId).toList())
        return shoppingCart.clearSellerCart(sellerId)
    }

    fun addOrUpdateComment(product: Product, comment: String) = viewModelScope.launch(backgroundDispatcher) {
        tagManager.tagAddCartCommentProduct(product.itemId)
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

    private fun setLoading(isLoading: Boolean) {
        _state.update { s -> s.copy(footerUiState = s.footerUiState.copy(isLoading = isLoading)) }
    }

    val isLoading get() = state.value.footerUiState.isLoading

    fun startLoading() {
        setLoading(true)
    }

    fun stopLoading() {
        setLoading(false)
    }

    fun setRecommendationFooterAction(recommendationScreen: Boolean) {
        _state.update { s ->
            s.copy(
                footerUiState = s.footerUiState.copy(
                    actionLabelRes = if (recommendationScreen) R.string.cart_recommendation_cta
                    else R.string.validate
                )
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

    private fun setCommercialGameIdConsent(gameId: Int, consent: Boolean) {
        if (consent) commercialGameIds.add(gameId) else commercialGameIds.remove(gameId)
    }

    fun getCommercialGameIds(): List<Int> = commercialGameIds.toList()

    fun addToCart(
        product: Product,
        toAddQuantity: Int
    ) = viewModelScope.launch(backgroundDispatcher) {
        startLoading()
        quantityUpdateUseCase.addToCartNoSync(product, toAddQuantity)
        syncCart().onErrorComplete().await()
        stopLoading()
    }

    fun getProductCountExcess(): Int {

        return (
            _state.value.carts.find { it.sellerId == ITM_SELLER_ID }?.cartHeaderUiState
                ?.productsCount ?: 0
            ) - QuantityUpdateUseCase.MAXIMUM_ITM_PRODUCTS_COUNT
    }

    interface Listener : ShoppingCartAnimationsListener
}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

abstract class BaseShoppingCartViewModel(
    val shoppingCart: ShoppingCart,
    val locale: Locale,
    val userStoresManager: UserStoresManager,
    val deliveriesUseCase: GetDeliveriesUseCase,
    protected val userSession: UserSession,
) : ViewModel() { // QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    fun observeDeliveries(): Single<Deliveries> {
        return userStoresManager.getStoreOrError()
            .flatMap { deliveriesUseCase.getDeliveries(it.id) }
    }

    var totalCartValorization: PreOrderStatus? = null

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
