package com.intermarche.moninter.ui.cart

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.BasketType
import com.intermarche.moninter.core.analytics.SCREEN_CART
import com.intermarche.moninter.core.analytics.SCREEN_CART_EMPTY
import com.intermarche.moninter.core.analytics.SCREEN_CART_NO_ECOM
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.AccountIncompleteException
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.EmptyCartException
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.InvalidAdvantageException
import com.intermarche.moninter.domain.checkout.MaximumItmProductsCountException
import com.intermarche.moninter.domain.checkout.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.domain.checkout.NoDeliveryOptionsException
import com.intermarche.moninter.domain.checkout.ServicePromoUnavailableException
import com.intermarche.moninter.domain.checkout.UserNotConnectedException
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.recommendation.RecommendationUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Purposes
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.cart.advertising.TensionCartViewModel
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationUseCase
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.htmlRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.shared.views.benefitsrecap.mapBenefits
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isNullOrEmpty
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.rx2.awaitFirst
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("LongParameterList", "TooManyFunctions", "LargeClass")
class ShoppingCartViewModel(
    private val userProfile: UserProfile,
    private val userSession: UserSession,
    private val userStoresManager: UserStoresManager,
    private val deliveriesUseCase: GetDeliveriesUseCase,
    private val recommendationUseCase: RecommendationUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val shoppingCartsUseCase: ShoppingCartsUseCase,
    advertisingUseCase: TensionCartUseCase,
    private val checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    val consentManager: ConsentManager,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ShoppingCartUiState(
            footerUiState = CheckoutFooterUiState(actionLabelRes = R.string.validate),
        ),
    )
    val state: StateFlow<ShoppingCartUiState> = _state

    private var filledCart: FilledSynchronizedItems? = null
    var deliveries: Deliveries? = null
    private var deliveryConflictToFix: DeliveryActivity.DeliveryError? = null

    sealed class SingleEvent {
        data class Toast(
            val message: LabelHolder,
            @StringRes val actionLabel: Int? = null,
            val action: (() -> Unit)? = null,
            val duration: SnackbarDuration = SnackbarDuration.Long,
        ) : SingleEvent()

        data class ToastCommonError(val throwable: Throwable) : SingleEvent()
        data class ShowProductsCountExceededDialog(val exceeded: Int) : SingleEvent()
        data class ShowBusinessErrorDialog(val titleRes: Int, val message: LabelHolder) :
            SingleEvent()

        data class ShowUnsynchronizedCartDialog(val onDismiss: (() -> Unit)) : SingleEvent()
        object GoToStoreLocator : SingleEvent()
        object GoToProductUniverses : SingleEvent()
        object GoToFavourite : SingleEvent()
        object GoToAuthentication : SingleEvent()
        object GoToCompleteAccount : SingleEvent()
        data class GoToCheckoutConflict(
            val deliveries: Deliveries,
            val conflicts: CheckoutConflicts,
        ) : SingleEvent()

        data class GoToRecommendations(val recommendedProducts: List<Product>) : SingleEvent()
        data class GoToCheckout(
            val deliveries: Deliveries,
            val commercialGameIds: List<Int>,
            @Deprecated("Delete with FF new_timeslots")
            val noItm: Boolean,
            val showAlcoholWarning: Boolean,
        ) : SingleEvent()

        object GoToSubstitution : SingleEvent()
        data class SignInSuccess(
            val hasCartChanged: Boolean,
            val hasStoreChanged: Boolean,
        ) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    var listener: Listener? = null

    val tensionCartViewModel = TensionCartViewModel(
        tensionCartUseCase = advertisingUseCase,
        viewModelScope = viewModelScope,
        consentManager = consentManager,
        tagManager = tagManager,
    )

    private val commercialGameIds = mutableSetOf<Int>()

    fun refreshCarts() = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(isRefreshing = true, emptyState = null) }
        setLoading(true)

        runSuspendCatching {
            userStoresManager.getStoreOrError().await()
        }.map {
            if (it.eCommerceIsAvailable()) {
                syncCarts()
            } else {
                _state.update { s ->
                    s.copy(
                        emptyState = EmptyStateModel(
                            titleRes = R.string.shopping_cart_no_ecommerce_title,
                            descRes = R.string.shopping_cart_no_ecommerce_message,
                            imageRef = R.drawable.img_cart,
                            primaryActionLabelRes = R.string.shopping_cart_no_ecommerce_action_label,
                            primaryAction = {
                                viewModelScope.launch {
                                    _singleEvent.emit(SingleEvent.GoToStoreLocator)
                                }
                            },
                        ),
                        tagScreenName = SCREEN_CART_NO_ECOM,
                    )
                }
            }
        }.onFailure {
            if (state.value.emptyState == null && state.value.carts.isEmpty()) {
                _state.update { it.copy(emptyState = buildErrorState()) }
            }
            _singleEvent.emit(SingleEvent.ToastCommonError(it))
        }
        _state.update { it.copy(isRefreshing = false) }
        setLoading(false)
    }

    private fun buildErrorState(): EmptyStateModel {
        return EmptyStateModel(
            titleRes = R.string.error_title,
            descRes = R.string.error_tech_message,
            imageRef = R.drawable.img_warning_connect,
            primaryActionLabelRes = R.string.retry,
            primaryAction = ::refreshCarts,
        )
    }

    private suspend fun syncCarts() {
        shoppingCartsUseCase.syncCarts().onSuccess { (carts, universes) ->
            filledCart = carts
            mapToUiState(
                universes = universes,
                filledCart = carts,
            )
            updateStateOnSyncCart(carts)
            checkDeliveryErrorFixed(carts)
        }.onFailure {
            if (state.value.emptyState == null && state.value.carts.isEmpty()) {
                _state.update { it.copy(emptyState = buildErrorState()) }
            }
            _singleEvent.emit(SingleEvent.ToastCommonError(it))
        }
    }

    private suspend fun updateStateOnSyncCart(carts: FilledSynchronizedItems) {
        tagContext.updateBasketType(getBasketType(carts))
        tensionCartViewModel.onNewCartsInfo(carts)

        if (carts.hasMkp()) {
            _singleEvent.emit(
                SingleEvent.Toast(
                    message = stringRes(R.string.shopping_cart_payment_online_message),
                    actionLabel = R.string.ok,
                    duration = SnackbarDuration.Indefinite,
                    action = null,
                ),
            )
        } else {
            freeShippingConditionUseCase.getAmountRemainingForFreeShipping()?.let {
                _singleEvent.emit(
                    SingleEvent.Toast(
                        message = stringRes(
                            R.string.shopping_cart_freeshipping_message,
                            PriceFormatter.itmPriceFormat(price = it),
                        ),
                    ),
                )
            } ?: if (carts.getITMCart()?.acceptsSubstitution == true &&
                shouldShowAlertUserSubstitution()
            ) {
                _singleEvent.emit(
                    SingleEvent.Toast(
                        message = stringRes(R.string.shopping_cart_substion_enable_message),
                        actionLabel = R.string.modify,
                        action = ::onClickChangeSubstitution,
                    ),
                )
                updateAlertUserSubstitutionTimesCount()
            } else {
                /* mandatory else */
            }
        }
    }

    @Suppress("ComplexCondition")
    private fun mapToUiState(
        universes: List<ProductCategory>,
        filledCart: FilledSynchronizedItems,
    ) {
        val animationsViewModel = mapAnimations(filledCart).takeIf { it.hasAnimations }

        val carts = filledCart.carts?.mapIndexedNotNull { index, cart ->
            if (cart.items.isEmpty()) {
                null
            } else {
                mapCartUiState(
                    universes = universes,
                    cart = cart,
                    cartNumber = index + 1,
                    cartsCount = filledCart.carts?.size ?: 0,
                )
            }
        } ?: emptyList()

        _state.update { s ->
            s.copy(
                exceededItems = shoppingCartsUseCase.popExceededQuantities().ifEmpty {
                    s.exceededItems
                },
                emptyState = if (carts.isEmpty()) {
                    EmptyStateModel(
                        titleRes = R.string.shopping_cart_empty_title,
                        descRes = if (isUserSignedIn) {
                            R.string.shopping_cart_empty_message
                        } else {
                            R.string.shopping_cart_not_connected_empty_message
                        },
                        primaryActionLabelRes = if (isUserSignedIn) {
                            R.string.shopping_cart_empty_action_label
                        } else {
                            R.string.shopping_cart_empty_not_connected_action_label
                        },
                        imageRef = R.drawable.img_cart,
                        primaryAction = {
                            viewModelScope.launch {
                                _singleEvent.emit(
                                    if (isUserSignedIn) {
                                        SingleEvent.GoToFavourite
                                    } else {
                                        SingleEvent.GoToProductUniverses
                                    },
                                )
                            }
                        },
                    )
                } else {
                    null
                },
                footerUiState = s.footerUiState
                    .copyTotalCommand(shoppingCartsUseCase.getTotalCommand(carts = filledCart))
                    .copy(isLoading = false),
                cartsCount = filledCart.carts?.size ?: 0,
                stockChangedItems = shoppingCartsUseCase.getStockChangedItems()
                    .ifEmpty { s.stockChangedItems },
                carts = carts,
                animationsViewModel = animationsViewModel,
                isAlcoholPresent = filledCart.isPresentAlcoholProduct,
                eCommerceAvailable = true,
                isUserConnected = isUserSignedIn,
                tagScreenName = if (carts.isEmpty()) {
                    SCREEN_CART_EMPTY
                } else {
                    SCREEN_CART
                },
            )
        }
    }

    private fun mapCartUiState(
        universes: List<ProductCategory>,
        cart: SynchronizedItems.Cart,
        cartNumber: Int,
        cartsCount: Int,
    ): CartUiState {
        return cart.items.partition { it.product.isAvailable }.let { (available, notAvailable) ->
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
                if (uncategorizedItems.isNotEmpty()) {
                    it + (uncategorized to uncategorizedItems)
                } else {
                    it
                }
            }

            val previous = _state.value.carts
                .find { cartUiState -> cartUiState.sellerId == cart.seller.id }
            CartUiState(
                sellerId = cart.seller.id,
                cartHeaderUiState = mapCartHeader(
                    cart = cart,
                    cartNumber = cartNumber,
                    cartsCount = cartsCount,
                ),
                benefits = cart.valorization?.let { valorization ->
                    mapBenefits(
                        valuations = valorization,
                        userProfile = userProfile,
                    )
                } ?: previous?.benefits,
                userAcceptsGlobalSubstitution = if (cart.seller.id == ITM_SELLER_ID) {
                    cart.acceptsSubstitution
                } else {
                    null
                },
                itemsByUniverse = itemsByCategory,
                unavailableItems = notAvailable.ifEmpty { null },
                unavailableItemsExpanded = if (notAvailable.size == 1) {
                    true
                } else {
                    previous?.unavailableItemsExpanded ?: false
                },
                onClickExpandUnvailableItems = ::onClickExpandUnavailableItems,
            )
        }
    }

    private fun mapCartHeader(
        cart: SynchronizedItems.Cart,
        cartNumber: Int,
        cartsCount: Int,
    ): CartHeaderUiState {
        val sellerName = cart.seller.name ?: ""
        val remainingAmountForFreeDelivery = cart.mkpStandardFreeDeliveryThresholdAmount?.let {
            (it - cart.amount).takeIf { remaining -> remaining > 0 }
        }
        return CartHeaderUiState(
            sellerId = cart.seller.id,
            sellerName = sellerName,
            price = PriceFormatter.format(price = cart.amount),
            cartsIndex = if (cartsCount > 1) {
                stringRes(R.string.op_cart_header_cart_number, cartNumber, cartsCount)
            } else {
                null
            },
            productsCount = cart.items.size,
            remainingAmountForFreeDelivery = remainingAmountForFreeDelivery?.let {
                MessageWithMoreInfoUiState(
                    message = htmlRes(
                        R.string.shopping_cart_header_mkp_free_shipping_threshold,
                        PriceFormatter.format(price = it),
                        sellerName,
                    ),
                    moreInfosTitle = stringRes(R.string.shopping_cart_mkp_free_shopping_dialog_title),
                    moreInfosMessage = stringRes(R.string.shopping_cart_mkp_free_shopping_dialog_message),
                )
            },
            onClickClearCart = ::onClearCart,
        )
    }

    fun resetUnavailableItemsExpanded() = viewModelScope.launch(Dispatchers.IO) {
        _state.update { s ->
            s.copy(
                carts = s.carts.map {
                    it.copy(
                        unavailableItemsExpanded = it.unavailableItems?.size == 1,
                    )
                },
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
                            clearShoppingCart(sellerId)
                        }
                    },
                    secondaryActionLabelRes = R.string.cancel,
                    secondaryAction = ::dismissDialog,
                ),
            )
        }
    }

    private fun shouldShowAlertUserSubstitution(): Boolean {
        return userProfile.getNumberOfShowSubstutionAlertUser() < NUMBER_OF_SUBSTITUTION_ALERT_TIMES_MAX
    }

    fun updateAlertUserSubstitutionTimesCount() {
        userProfile.updateNumberOfShowSubstutionAlertUser()
    }

    private fun onClickExpandUnavailableItems(expanded: Boolean, sellerId: String) {
        _state.update { uiState ->
            uiState.copy(
                carts = uiState.carts.map { cartUiState ->
                    if (cartUiState.sellerId == sellerId) {
                        cartUiState.copy(unavailableItemsExpanded = expanded)
                    } else {
                        cartUiState
                    }
                },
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
                    userProfile.isAnimationConsentAccepted(animationId = shopAnimation.id)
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
                    userProfile.saveConsentAnimation(
                        animationId = animation.id,
                        accepted = checked,
                    )
                    listener?.onJackpotChecked(checked, animation)
                }

                override fun onGotoShop(shopId: String) {
                    listener?.onGotoShop(shopId)
                }

                override fun onGotoUrl(url: String) {
                    listener?.onGotoUrl(url)
                }
            },
        )

        return animations
    }

    fun onDeleteUnavailableItems() = viewModelScope.launch(backgroundDispatcher) {
        setLoading(true)

        val unAvailable = state.value.carts.flatMap { it.unavailableItems ?: emptyList() }
        val undoRemove = unAvailable.map { it.product to it.quantityIncrementCount }
        runSuspendCatching {
            quantityUpdateUseCase.addAllToCartNoSync(
                unAvailable.map { it.product to -it.quantityIncrementCount },
            )
            syncCarts()
        }.onSuccess {
            _singleEvent.emit(
                SingleEvent.Toast(
                    message = stringRes(
                        if (undoRemove.size > 1) {
                            R.string.shopping_cart_cancel_deletion_message_list
                        } else {
                            R.string.shopping_cart_cancel_deletion_message
                        },
                    ),
                    actionLabel = R.string.shopping_cart_cancel_deletion_action,
                    action = { addListOfProductToCart(undoRemove) },
                ),
            )
        }.onFailure {
            _singleEvent.emit(SingleEvent.ToastCommonError(it))
        }
        setLoading(false)
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) =
        viewModelScope.launch(backgroundDispatcher) {
            quantityUpdateUseCase.addAllToCartNoSync(productsQuantity)
            syncCarts()
        }

    private suspend fun clearShoppingCart(sellerId: String) = withContext(backgroundDispatcher) {
        shoppingCartsUseCase.clearSellerCart(sellerId).onSuccess {
            tagManager.sendClearCartECOM(it)
        }.onFailure {
            Timber.e(it)
            _singleEvent.emit(SingleEvent.ToastCommonError(it))
        }.getOrNull().let {
            syncCarts()
        }
    }

    val isUserSignedIn: Boolean
        get() = userSession.isSignedIn()

    fun observeStore() = userStoresManager.observeStoreStatus()

    fun onExceededItemsViewed() {
        _state.update { it.copy(exceededItems = null) }
    }

    fun onStockChangedViewed() {
        _state.update { it.copy(stockChangedItems = null) }
    }

    fun onClickChangeSubstitution() {
        viewModelScope.launch { _singleEvent.emit(SingleEvent.GoToSubstitution) }
    }

    fun onContinueWithoutServicePromo() = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(unavailableServicePromoItems = null) }
        validate()
    }

    fun onUnavailableServicePromoItemsViewed() {
        _state.update { it.copy(unavailableServicePromoItems = null) }
    }

    fun setLoading(isLoading: Boolean) {
        _state.update { s -> s.copy(footerUiState = s.footerUiState.copy(isLoading = isLoading)) }
    }

    val isLoading get() = state.value.footerUiState.isLoading

    private fun setCommercialGameIdConsent(gameId: Int, consent: Boolean) {
        if (consent) commercialGameIds.add(gameId) else commercialGameIds.remove(gameId)
    }

    fun addToCart(
        product: Product,
        toAddQuantity: Int,
    ) = viewModelScope.launch(backgroundDispatcher) {
        setLoading(true)
        quantityUpdateUseCase.addToCartNoSync(product, toAddQuantity)
        syncCarts()
        setLoading(false)
    }

    fun removeFromCart(product: Product, oldQuantity: Int) {
        viewModelScope.launch(backgroundDispatcher) {
            setLoading(true)
            quantityUpdateUseCase.addToCartNoSync(product, -oldQuantity)
            _singleEvent.emit(
                SingleEvent.Toast(
                    message = stringRes(R.string.shopping_cart_cancel_deletion_message),
                    actionLabel = R.string.shopping_cart_cancel_deletion_action,
                    action = { addToCart(product, oldQuantity) },
                ),
            )
            syncCarts()
            setLoading(false)
        }
    }

    private fun getBasketType(carts: FilledSynchronizedItems): BasketType {
        val isItmPresent = carts.getITMCart() != null
        val sellerCount = carts.carts?.size ?: 0
        return when {
            !isItmPresent -> BasketType.MKP
            sellerCount == 1 -> BasketType.ITM
            else -> BasketType.MIXTE
        }
    }

    private val hasItmCart get() = state.value.carts.any { it.sellerId == ITM_SELLER_ID }

    fun onCheckoutConflictResult(forceSync: Boolean?) {
        forceSync?.let { validate(it) } ?: run {
            deliveries = null
        }
    }

    fun signOut() = userSession.signOut()

    fun onClickValidate() = viewModelScope.launch(backgroundDispatcher) {
        if (isLoading) return@launch

        tagManager.sendCheckoutNext(ShoppingCartActivity::class.java.simpleName)

        validate()
    }

    fun validate(forceSync: Boolean = false) = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(isLoadingMain = true) }
        setLoading(true)
        if (forceSync) {
            deliveries = null
        }

        deliveries?.let { goToCheckout(it) } ?: run { getDeliveries() }
    }

    private suspend fun getDeliveries() {
        deliveryConflictToFix = null
        if (!FeatureFlippingConfig.isAnonymousCartEnabled() && !userSession.isSignedIn()) {
            _singleEvent.emit(SingleEvent.GoToAuthentication)
        } else {
            shoppingCartsUseCase.synchronizeCartBeforeCheckout()
            deliveriesUseCase.getDeliveries()
                .onFailure {
                    handleDeliveriesErrors(it)
                    _state.update { it.copy(isLoadingMain = false) }
                    setLoading(false)
                }
                .onSuccess {
                    deliveries = it
                    if (!proposeRecommendations()) {
                        goToCheckout(it)
                    }
                }
        }
    }

    private suspend fun proposeRecommendations(): Boolean {
        return if (hasItmCart) {
            val consent = consentManager.checkPurposes(Purposes.CONTENT_PERSONALIZED)
            val recommendedProducts = recommendationUseCase.getRecommendationForITMCart(consent)
            if (recommendedProducts.isNotEmpty()) {
                setLoading(false)
                _state.update { it.copy(isLoadingMain = false) }
                _singleEvent.emit(SingleEvent.GoToRecommendations(recommendedProducts))
                true
            } else {
                false
            }
        } else {
            false
        }
    }

    private suspend fun goToCheckout(deliveries: Deliveries) {
        userProfile.saveTimeStartTunnel(System.currentTimeMillis())
        this.deliveries = null
        _singleEvent.emit(
            SingleEvent.GoToCheckout(
                deliveries = deliveries,
                commercialGameIds = commercialGameIds.toList(),
                noItm = !hasItmCart,
                showAlcoholWarning = state.value.isAlcoholPresent,
            ),
        )
    }

    private suspend fun checkDeliveryErrorFixed(carts: FilledSynchronizedItems) {
        deliveryConflictToFix?.let { deliveryError ->
            val error = deliveryError.error
            when (error) {
                is DeliveryMethod.Error.VolumeConflict -> {
                    if ((
                            carts.getITMCart()?.volume
                                ?: Double.MAX_VALUE
                            ) <= error.authorizedVolume.toDouble()
                    ) {
                        deliveryConflictToFix = null
                        _singleEvent.emit(
                            SingleEvent.Toast(
                                message = stringRes(
                                    if (deliveryError.accessMode == Store.AccessMode.DRIVE24) {
                                        R.string.shopping_cart_fixerror_max_volume_drive24
                                    } else {
                                        R.string.shopping_cart_fixerror_max_volume_shipping
                                    },
                                ),
                            ),
                        )
                    }
                }

                else -> {}
            }
        }
    }

    fun onCheckoutResult(
        resultCode: Int,
        deliveries: Deliveries?,
        deliveryError: DeliveryActivity.DeliveryError?,
    ) = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(isLoadingMain = false) }

        if (resultCode == DeliveryMethodsActivity.CUMBERSOME_DELETION_RESULT_CODE) {
            _singleEvent.emit(
                SingleEvent.Toast(
                    message = stringRes(R.string.shopping_cart_cumbersome_products_deleted),
                ),
            )
        } else if (resultCode == DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_CODE &&
            deliveries != null
        ) {
            handleConflictsError(
                DeliveriesConflictFoundException(
                    deliveries = deliveries,
                    null,
                    Throwable("cart conflict"),
                ),
            )
        } else if (resultCode == DeliveryActivity.DELIVERY_ERROR) {
            deliveryConflictToFix = deliveryError
        } else if (resultCode == DeliveryActivity.RESULT_RELOAD_DELIVERIES) {
            validate(forceSync = true)
        }
    }

    @Suppress("CyclomaticComplexMethod", "LongMethod")
    private suspend fun handleDeliveriesErrors(throwable: Throwable) {
        when (throwable) {
            is UserNotConnectedException ->
                _singleEvent.emit(SingleEvent.GoToAuthentication)

            is AccountIncompleteException ->
                _singleEvent.emit(SingleEvent.GoToCompleteAccount)

            is MaximumItmProductsCountException ->
                _singleEvent.emit(SingleEvent.ShowProductsCountExceededDialog(throwable.exceed))

            is EmptyCartException -> {} // Empty cart view is explicit enough.

            is ServicePromoUnavailableException -> {
                this.deliveries = throwable.deliveries
                throwable.deliveries.conflict?.servicePromoUnavailable?.let { itemIds ->
                    _state.update { s ->
                        s.copy(
                            unavailableServicePromoItems = shoppingCartsUseCase.getItemsByIds(
                                itemIds,
                            ),
                        )
                    }
                }
            }

            is InvalidAdvantageException -> {
                this.deliveries = throwable.deliveries
                throwable.deliveries.conflict?.let {
                    _singleEvent.emit(SingleEvent.GoToCheckoutConflict(throwable.deliveries, it))
                }
            }

            is BusinessException -> {
                val message: LabelHolder = when (throwable) {
                    is MinimumOrderAmountNotReachedException -> {
                        tagManager.tagScreenView(ShoppingCartActivity.MINIMUM_CART_DIALOG_SCREEN_TAG)
                        stringRes(
                            R.string.shopping_cart_validation_warning_dialog_msg,
                            PriceFormatter.format(price = throwable.minDeliveryAmount),
                        )
                    }

                    is NoDeliveryOptionsException -> {
                        stringRes(R.string.shopping_cart_no_options_warning_dialog_msg)
                    }

                    else -> {
                        CrashlyticsExceptionReporter.reportNotFatalException(
                            throwable,
                            "while calling getDeliveries in shoppingCart",
                        )
                        stringRes(R.string.error_operation_failed)
                    }
                }
                _singleEvent.emit(
                    SingleEvent.ShowBusinessErrorDialog(
                        titleRes = R.string.shopping_cart_validation_warning_dialog_title,
                        message = message,
                    ),
                )
            }

            is DeliveriesConflictFoundException -> handleConflictsError(throwable)

            else ->
                _singleEvent.emit(SingleEvent.ToastCommonError(throwable))
        }
    }

    private suspend fun handleConflictsError(throwable: DeliveriesConflictFoundException) {
        throwable.deliveries.conflict?.let {
            val itmDeliveries = throwable.deliveries.itmDeliveryMethods
            val mkpDeliveries = throwable.deliveries.mkpDeliveries
            val deliveries = throwable.deliveries
            this.deliveries = deliveries

            when {
                it.isCommonError -> {
                    if (itmDeliveries != null || mkpDeliveries?.isNotEmpty() == true) {
                        goToCheckout(deliveries)
                    } else {
                        _singleEvent.emit(SingleEvent.ToastCommonError(throwable))
                    }
                }

                it.unsynchronizedItems.isNotEmpty() ->
                    _singleEvent.emit(
                        SingleEvent.ShowUnsynchronizedCartDialog(
                            onDismiss = ::refreshCarts,
                        ),
                    )

                it.unavailableProducts.isNotEmpty() ->
                    _singleEvent.emit(SingleEvent.GoToCheckoutConflict(deliveries, it))

                else ->
                    _singleEvent.emit(SingleEvent.GoToCheckoutConflict(deliveries, it))
            }
        } ?: kotlin.run {
            _singleEvent.emit(SingleEvent.ToastCommonError(throwable))
        }
    }

    fun checkCartAndStoreAfterSignIn() = viewModelScope.launch(backgroundDispatcher) {
        runSuspendCatching {
            checkoutAuthenticationUseCase.observeShopOrCartUpdates()
                .awaitFirst()
        }.onSuccess {
            _singleEvent.emit(SingleEvent.SignInSuccess(it.first, it.second))
        }.onFailure { Timber.e(it) }
    }

    interface Listener : ShoppingCartAnimationsListener
}

interface ShouldLogoutListener {
    fun onShouldLogout()
}

const val NUMBER_OF_SUBSTITUTION_ALERT_TIMES_MAX = 3

@Suppress("LongParameterList")
class ShoppingCartViewModelFactory(
    private val userProfile: UserProfile,
    private val userSession: UserSession,
    private val userStoresManager: UserStoresManager,
    private val deliveriesUseCase: GetDeliveriesUseCase,
    private val recommendationUseCase: RecommendationUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val shoppingCartsUseCase: ShoppingCartsUseCase,
    private val advertisingUseCase: TensionCartUseCase,
    private val checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext,
    private val consentManager: ConsentManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ShoppingCartViewModel(
            userProfile = userProfile,
            userSession = userSession,
            userStoresManager = userStoresManager,
            deliveriesUseCase = deliveriesUseCase,
            recommendationUseCase = recommendationUseCase,
            freeShippingConditionUseCase = freeShippingConditionUseCase,
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
            advertisingUseCase = advertisingUseCase,
            checkoutAuthenticationUseCase = checkoutAuthenticationUseCase,
            tagManager = tagManager,
            tagContext = tagContext,
            consentManager = consentManager,
        ) as T
    }
}
