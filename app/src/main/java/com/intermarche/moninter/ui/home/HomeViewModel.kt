package com.intermarche.moninter.ui.home

import android.net.Uri
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.showOnHomePage
import com.intermarche.moninter.data.util.isFRFlavor
import com.intermarche.moninter.data.util.isPTFlavor
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.account.isAccountIncomplete
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_HOME
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProduct
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProductUseCase
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.INELIGIBLE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.remoteActions.RemoteActionUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActions
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.FROM_GRAVITY_REMOTE
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.TEMPLATE_HOME_ROW
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStore
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.replayWhen
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.ABTest
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.discount.formatVisitsInfos
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.home.v2.HomePromoShopsViewModel
import com.intermarche.moninter.ui.home.v2.HomeRemoteBannerViewModel
import com.intermarche.moninter.ui.home.v2.HomeRemoteCardViewModel
import com.intermarche.moninter.ui.home.v2.HomeRemoteContainer
import com.intermarche.moninter.ui.home.v3.homepromotion.HomePromotionSliderState
import com.intermarche.moninter.ui.home.v3.homepromotion.homePromotionSliderEmptyState
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeGasPricesViewModel
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsViewModel
import com.intermarche.moninter.ui.home.view.HomeTgTgViewModel
import com.intermarche.moninter.ui.loyalty.mapToPortugalUiState
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.QUADRIPTIQUE_HOME_POSITION
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.formatPriceFromDecimals
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.rx2.asFlow
import kotlinx.coroutines.withContext
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

@Suppress("LongParameterList", "LargeClass", "TooManyFunctions")
class HomeViewModel(
    val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val shopAnimationsRepository: ShopAnimationsRepository,
    private val orderPlacedRepository: OrdersPlacedRepository,
    private val loyaltyRepository: LoyaltyRepository,
    private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
    private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
    private val userSession: UserSession,
    private val syncAccountInteractor: SyncAccountInteractor,
    private val androidResources: AndroidResources,
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val tgtgRepository: TGTGRepository,
    val luckyCartUseCase: LuckyCartUseCase,
    tagContext: TagContext,
    val onlinePreferences: OnlinePreferences,
    val remoteHomeRowRepo: RemoteHomeRowRepo,
    val remoteAssetsRepo: RemoteAssetsRepo,
    val remoteActionUseCase: RemoteActionUseCase,
    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
    gasStationUseCase: GasStationUseCase,
    getDynamicUiUseCase: GetDynamicUiUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    val incidentsUseCase: IncidentsUseCase,
    val productSearchRepository: ProductSearchRepository,
    val tagManager: TagManager,
    val retailMediaUseCase: RetailMediaUseCase,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    private val consumerPromotionProductUseCase: ConsumerPromotionProductUseCase,
    private val ticketsUseCase: TicketsUseCase,
    private val abTest: ABTest,
    private val consentManager: ConsentManager,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    val calendar: Calendar = Calendar.getInstance(),
    val uiDispatcher: CoroutineDispatcher = Dispatchers.Main,
    val lifecycleOwner: LifecycleOwner = ProcessLifecycleOwner.get()
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext),
    DefaultLifecycleObserver,
    ProductRegularListener {
    companion object {
        const val SIZE_OF_PRODUCT_SHOP_SLIDER = 5
    }

    val viewModelItems: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val disposables = CompositeDisposable()
    private val homeShopsDisposables = CompositeDisposable()
    private val remoteEditoDisposables = CompositeDisposable()

    private val _consumerPromotionProductBottomSheetState = MutableSharedFlow<Boolean>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply {
        tryEmit(false)
    }
    val consumerPromotionProductBottomSheetState: SharedFlow<Boolean> = _consumerPromotionProductBottomSheetState

    private val _currentPromotionProducts: MutableStateFlow<List<Product>> =
        MutableStateFlow(emptyList())
    val currentPromotionProducts: StateFlow<List<Product>> = _currentPromotionProducts

    private val uiLifeCycleDisposable = CompositeDisposable()
    private val homeShopAnimationDisposable = CompositeDisposable()
    val onAddToShoppingCart: MutableLiveData<Triple<CellProductModel, Boolean, String?>> =
        MutableLiveData()
    val onShowProductDetails: MutableLiveData<Product> =
        MutableLiveData()
    val onAddToShoppingList: MutableLiveData<Product> = MutableLiveData()
    val goToUrl: MutableLiveData<Pair<Uri, String?>> = MutableLiveData()
    val goToShop: MutableLiveData<String> = MutableLiveData()
    val luckyCartAd: MutableLiveData<LuckyCartAd?> = MutableLiveData()
    private val loyaltyRetry = BehaviorSubject.createDefault(FeatureFlippingConfig.isHomeBlocFidRetryEnabled())
    private val lastOrderRetry = BehaviorSubject.createDefault(Unit)
    private val shopAnimationRetry = PublishSubject.create<Unit>()
    private val nextSlotRetry = PublishSubject.create<Unit>()
    private var updateStoreDetails: Boolean = true

    var quadriptiqueViewModel: QuadriptiqueViewModel? = null
    val onProspectusItemTitleClicked: LiveEvent<Unit> = LiveEvent()
    private val _homePromotionSliderState: MutableStateFlow<HomePromotionSliderState> =
        MutableStateFlow(homePromotionSliderEmptyState())
    val homePromotionSliderState: StateFlow<HomePromotionSliderState> = _homePromotionSliderState
    private val _showAccountIncompleteFlow = MutableSharedFlow<Boolean>()
    val showAccountIncompleteFlow: SharedFlow<Boolean> = _showAccountIncompleteFlow

    private val _lastOrderFlow =
        MutableSharedFlow<OrderPlaced?>(extraBufferCapacity = 1, onBufferOverflow = DROP_OLDEST)
    private var fetchHomeShopProductListJob: Job? = null

    private val homePromoShopsViewModel by lazy {
        HomePromoShopsViewModel(onShopRedirection = { homeShop ->
            goToShop.value = homeShop.shopId
        }, onProspectusRedirection = {
            onProspectusItemTitleClicked.pushEvent(Unit)
        })
    }

    fun onHomeShopSelected(homeShop: HomeShop) {
        _homePromotionSliderState.update { state ->
            state.copy(selectedHomeShopId = homeShop.shopId)
        }
    }

    val homeGalleries by lazy {
        HomeGalleryViewModel()
    }
    val homeTgTgViewModel by lazy {
        HomeTgTgViewModel { url ->
            goToUrl.value = Pair(Uri.parse(url), null)
        }
    }

    val isFrFlavor = isFRFlavor()

    val gasPricesViewModel by lazy {
        if (FeatureFlippingConfig.isGasStationHomeEnabled()) {
            HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)
        } else {
            null
        }
    }

    fun showAllConsumerProducts() {
        viewModelScope.launch {
            _consumerPromotionProductBottomSheetState.emit(true)
        }
    }

    fun trackLoyaltyBloc() {
        viewModelScope.launch(backgroundDispatcher) {
            state.map { it.consumerPromotionBlocLoyaltyState.loyaltyType }
                .distinctUntilChanged()
                .onEach { loyaltyType ->
                    if (loyaltyType == LoyaltyType.WITH_LOYALTY_CARD) {
                        tagManager.tagScreenView(
                            TagManager.BLOC_LOYALTY,
                            overrideTagName = TagManager.ConsumerLoyaltyCardType.WITH_LOYALTY_CARD.value
                        )
                    } else if (loyaltyType == LoyaltyType.WITHOUT_LOYALTY_CARD) {
                        tagManager.tagScreenView(
                            TagManager.BLOC_LOYALTY,
                            overrideTagName = TagManager.ConsumerLoyaltyCardType.WITHOUT_LOYALTY_CARD.value
                        )
                    }
                }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        viewModelScope.launch {
            _homePromotionSliderState.map {
                it.selectedHomeShopId
            }.distinctUntilChanged().filterNotNull().collectLatest {
                fetchHomeShopProductList(it)
            }
        }
        if (FeatureFlippingConfig.isAbTestSliderHomePageEnabled()) {
            abTest.isAbTestShowHomeShopsSliderEnabled.onEach { showPromoShops ->
                homePromoShopsViewModel.isVisible.set(showPromoShops)
                _homePromotionSliderState.update { it.copy(isVisible = !showPromoShops) }
            }.launchIn(viewModelScope)
        }

        disposables += Observable.combineLatest(
            shoppingCart.observeItems(CartType.ALL).distinctUntilChanged(),
            onlinePreferences.observeAccount().distinctUntilChanged()
        ) { items, account ->
            Pair(items, account)
        }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                val account = it.second.value
                _homePromotionSliderState.update { state ->
                    state.copy(
                        productList = state.productList.map {
                            val shoppingCartItem =
                                shoppingCart[it.product.getIdProduct()]
                            it.product.toCellModel(
                                item = shoppingCartItem,
                                locale = countryLocale,
                                resources = androidResources
                            )
                        },
                        isAddToShoListAllowed = account != null
                    )
                }
                viewModelScope.launch {
                    if (account?.isAccountIncomplete() == true) {
                        _showAccountIncompleteFlow.emit(true)
                    }
                }
            }, {
            })
        addBaseHomeBlocs()
        fetchConsumerPromotionProducts()
        fetchConsumerLoyaltyInfo()
        handleReceiptBloc()
    }

    private fun addBaseHomeBlocs() {
        viewModelScope.launch(backgroundDispatcher) {
            val localViewItems = mutableListOf<HomeItemViewModel>(
                homePromoShopsViewModel,
                homeGalleries
            )
            gasPricesViewModel?.let {
                localViewItems.add(it)
            }
            localViewItems.sortedBy { it.key.position }

            withContext(uiDispatcher) {
                if (!viewModelItems.isEmpty()) viewModelItems.clear()
                viewModelItems.addAll(localViewItems)
                setupQuadriptique()
                setHomeShopsAndGalleries(false)
                setShopAnimation()
                remoteEditoDisposables += addRemoteRows()
            }
        }
    }

    @Suppress("LongMethod")
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        gasPricesViewModel?.refresh()
        uiLifeCycleDisposable += observeStore().switchMap { storeStatus ->
            Observable.just(storeStatus).concatWith(nextSlotRetry.map { storeStatus })
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                refreshStoreData(it)
            }, {
                Timber.e(it)
            })
        uiLifeCycleDisposable += loadLuckyCartBanner().subscribe({
            luckyCartAd.value = it.safeGet()
        }, {
            luckyCartAd.value = null
        })
        if (isFRFlavor()) {
            uiLifeCycleDisposable += loyaltyLastOrderZip
                .distinctUntilChanged()
                .subscribe({ (lastOrder, loyaltyState, numberVisitToBonus) ->
                    updateFidAndLastOrderUi(
                        lastOrder = lastOrder,
                        loyaltyState = loyaltyState,
                        numberVisitToBonus = numberVisitToBonus,
                        loyaltyPortugalUiState = null
                    )
                }, {
                    Timber.e(it.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${HomeActivity::class.java.simpleName}OnResume"
                    )
                })
        }
        if (isPTFlavor()) {
            uiLifeCycleDisposable += Observable.zip(
                lastOrderMaybe,
                loyaltyMaybe
            ) { uiPendingOrder: Optional<UiLastOrder>, loyaltyState: LoyaltyState ->
                Triple(uiPendingOrder, loyaltyState, loyaltyState.infos?.mapToPortugalUiState())
            }.distinctUntilChanged()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    updateFidAndLastOrderUi(
                        lastOrder = it.first,
                        loyaltyState = it.second,
                        numberVisitToBonus = -1,
                        loyaltyPortugalUiState = it.third
                    )
                }, {
                    Timber.e(it.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${HomeActivity::class.java.simpleName}OnResume"
                    )
                })
        }

        uiLifeCycleDisposable += tgtgDisposable()

        uiLifeCycleDisposable += requestAccountSync()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    updateUserWelcomeMessage()
                },
                { Timber.e(it, "Account sync failed") }
            )
        updateUserWelcomeMessage()
    }

    private fun updateUserWelcomeMessage() {
        viewModelScope.launch(backgroundDispatcher) {
            val userFirstName: String? = userProfile.getAccount()?.firstName
            val welcomeMsgRes = getWelcomeMsg(!userFirstName.isNullOrBlank())
            _state.update {
                it.copy(
                    headerState = it.headerState.copy(
                        userName = userFirstName?.trim().orEmpty(),
                        messagePrefixRes = welcomeMsgRes
                    )
                )
            }
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        uiLifeCycleDisposable.clear()
    }

    fun shopAnimations(animations: List<ShopAnimation>, listener: HomeShopAnimationsListener) =
        HomeShopAnimationsViewModel(animations, listener)

    fun observeSearchType(): Observable<Optional<SearchType>> = observeSearchType(storesManager)

    fun observeStore(): Observable<StoreStatus> {
        val observable = storesManager.observeStoreStatus(false, updateStoreDetails)
        if (updateStoreDetails) {
            updateStoreDetails = false
        }
        return observable
    }

    fun forceRefreshStore(): Single<Store> {
        return storesManager.getStoreOrError(true)
    }

    fun observeLastOrder(): Observable<Optional<UiLastOrder>> {
        return lastOrderRetry.flatMapSingle {
            if (userSession.isSignedIn()) {
                orderPlacedRepository.placedOrders(
                    accountId = userProfile.getAuthProfile()!!.accountId,
                    withOnGoing = true,
                    withFulfilled = true,
                    withProductDetails = false,
                    withStoreDetails = true,
                    withBillingAddress = false,
                    resultCount = 1,
                    storeId = userLocalStoreRepository.getLocalStore()?.id
                        ?: ""
                ).map { orderList ->
                    _lastOrderFlow.tryEmit(orderList.firstOrNull())
                    orderList.firstOrNull {
                        val orderDelay = remoteParamsUseCase.getRemoteHomeOrderDisplayDaysNumber()
                        it.showOnHomePage(orderDelay)
                    }?.let { order ->
                        Optional(
                            order.toUiLastOrder(
                                androidResources,
                                userProfile.getAccount()?.firstName,
                                remoteOrderStatusConfig =
                                remoteOrderStatusConfigUseCase
                                    .remoteOrderStatusConfig
                            )
                        )
                    } ?: Optional()
                }.subscribeOn(ItmSchedulers.io())
            } else {
                _lastOrderFlow.tryEmit(null)
                Single.just(Optional())
            }
        }
    }

    sealed class SingleEvent {
        data class TagStickersBalance(val sitckersBalance: List<LoyaltyState.StickersBalance>) :
            SingleEvent()
    }

    private val _singleEvent =
        MutableSharedFlow<SingleEvent>(extraBufferCapacity = 1, onBufferOverflow = DROP_OLDEST)
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    private fun updateFidAndLastOrderUi(
        lastOrder: Optional<UiLastOrder>,
        loyaltyState: LoyaltyState?,
        numberVisitToBonus: Int,
        loyaltyPortugalUiState: LoyaltyPortugalUiState?
    ) {
        loyaltyState?.infos?.stickersBalances?.let {
            _singleEvent.tryEmit(SingleEvent.TagStickersBalance(it))
        }
        _state.update {
            it.copy(
                orderInfo = lastOrder.value,
                loyaltyState = Triple(
                    loyaltyState,
                    if (isFRFlavor()) {
                        formatVisitsInfos(
                            loyaltyState?.infos,
                            numberVisitToBonus,
                            LocalDate.now().monthValue - 1
                        )
                    } else {
                        null
                    },
                    if (isFRFlavor()) null else loyaltyPortugalUiState
                )
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun fetchConsumerPromotionProducts() {
        combine(
            flow = _lastOrderFlow.conflate().mapLatest { lastOrder ->
                if (lastOrder == null) {
                    Result.success(ConsumerPromotionProduct(products = emptyList()))
                } else {
                    consumerPromotionProductUseCase.getConsumerPromotionProducts()
                }
            },
            flow2 = abTest.isAbTestShowHomeBlocProductNumberEnabled
        ) { data, isShowProductNumberEnabled ->
            val promotionProducts = data.getOrNull()
            val nextPromotionUiState = promotionProducts?.takeUnless { it.products.isEmpty() }
                ?.let { consumerPromotionProduct ->
                    val (type, label) = if (isShowProductNumberEnabled) {
                        PromotionType.PROMOTION_PRODUCT to androidResources.getString(
                            R.string.home_high_light_message_connected_user,
                            consumerPromotionProduct.products.size,
                        )
                    } else {
                        PromotionType.NEUTRAL_PROMOTION_PRODUCT to androidResources.getString(
                            R.string.home_high_light_message_connected_user_whithout_product_number,
                        )
                    }
                    ConsumerPromotionProductUiDataState(
                        blocType = type,
                        highLightText = label,
                        secondaryText = androidResources
                            .getString(R.string.home_secondary_message_connected_user)
                    )
                } ?: ConsumerPromotionProductUiDataState(
                highLightText = androidResources.getString(
                    R.string.home_high_light_message_disconnected_user
                ),
                secondaryText = androidResources.getString(
                    R.string.home_secondary_message_disconnected_user
                )
            )
            _state.update {
                it.copy(
                    consumerPromotionProductUiDataState = nextPromotionUiState
                )
            }
            _currentPromotionProducts.update {
                promotionProducts?.products ?: emptyList()
            }
        }.launchIn(viewModelScope + backgroundDispatcher)
    }

    private fun handleReceiptBloc() {
        viewModelScope.launch(backgroundDispatcher) {
            if (FeatureFlippingConfig.isHomeBlocShowReceiptEnabled()) {
                _lastOrderFlow.conflate().mapLatest { order ->
                    order == null && ticketsUseCase.hasUserReceipt()
                }.onEach { showReceiptBloc ->
                    _state.update { it.copy(showReceipt = showReceiptBloc) }
                    if (showReceiptBloc) {
                        tagManager.tagScreenView(appellant = TagManager.SCREEN_IMPRESSION_BLOC_HOME_RECEIPT)
                    }
                }.flowOn(backgroundDispatcher).launchIn(viewModelScope + backgroundDispatcher)
            }
        }
    }

    private fun refreshStoreData(storeStatus: StoreStatus) {
        viewModelScope.launch(backgroundDispatcher) {
            val store = storeStatus.toStore()
            val nextTimeSlots = storeNextTimeSlotInteractor.getNextTimeSlots(store?.id)
            _state.update { oldState ->
                oldState.copy(
                    store = store,
                    driveTimeSlot = nextTimeSlots.firstOrNull {
                        it.accessMode != Store.AccessMode.SHIPPING
                    },
                    ladTimeSlot = nextTimeSlots.firstOrNull {
                        it.accessMode == Store.AccessMode.SHIPPING
                    }
                )
            }
        }
    }

    fun observeLoyalty(): Observable<LoyaltyState?> {
        return loyaltyRetry.flatMap { force ->
            userProfile.observeAccount()
                .subscribeOn(ItmSchedulers.io())
                .flatMapSingle { account ->
                    when {
                        !account.isPresent -> Single.just(LoyaltyState(null, NOT_CONNECTED))
                        account.get().isPro -> Single.just(LoyaltyState(null, INELIGIBLE))
                        account.get().loyaltyCard == null -> Single.just(
                            LoyaltyState(
                                null,
                                NO_LOYALTY
                            )
                        )

                        else -> account.get().toLoyaltyIdentifiers().let {
                            loyaltyRepository.getLoyaltyInfos(
                                loyaltyIdentifiers = it!!,
                                dateTime = ZonedDateTime.now(),
                                forceLoad = force
                            )
                        }
                    }
                }
        }
    }

    private fun fetchConsumerLoyaltyInfo() {
        disposables += loyaltyMaybe
            .map { loyaltyState ->
                if (loyaltyState.status == LoyaltyState.Status.OK) {
                    val balance = loyaltyState.infos?.balance?.formatPriceFromDecimals() ?: "-"
                    val dateTime = (loyaltyState.infos?.dateTime ?: ZonedDateTime.now()).let {
                        DateFormatter.format(it)
                    }
                    Triple(balance, dateTime, loyaltyState.status)
                } else {
                    Triple("", DateFormatter.format(ZonedDateTime.now()), loyaltyState.status)
                }
            }
            .subscribeOn(ItmSchedulers.io())
            .onErrorReturn {
                Triple("", DateFormatter.format(ZonedDateTime.now()), LoyaltyState.Status.NO_LOYALTY)
            }
            .subscribe { (loyaltyBalance, dateTime, status) ->
                verifyStatus(loyaltyBalance, dateTime, status)
            }
    }

    private fun verifyStatus(
        loyaltyBalance: String,
        dateTime: String,
        status: LoyaltyState.Status
    ) {
        _state.update {
            if (status == LoyaltyState.Status.OK) {
                it.copy(
                    consumerPromotionBlocLoyaltyState = it.consumerPromotionBlocLoyaltyState.copy(
                        blocLoyaltyHighLightText = loyaltyBalance,
                        blocLoyaltySecondaryText = dateTime,
                        loyaltyType = LoyaltyType.WITH_LOYALTY_CARD
                    )
                )
            } else {
                it.copy(
                    consumerPromotionBlocLoyaltyState = ConsumerPromotionBlocLoyaltyState(
                        blocLoyaltyHighLightText =
                        androidResources.getString(R.string.home_no_loyalty_desc_bold_new_bloc),
                        blocLoyaltySecondaryText =
                        androidResources.getString(R.string.home_no_loyalty_desc_regular_new_bloc)
                    )
                )
            }
        }
    }

    private val lastOrderMaybe = observeLastOrder()
        .subscribeOn(ItmSchedulers.io())
        .onErrorReturn {
            Timber.e(it)
            empty()
        }

    val loyaltyMaybe = observeLoyalty()
        .subscribeOn(ItmSchedulers.io())
        .onErrorReturn {
            Timber.e(it)
            LoyaltyState(null, NOT_CONNECTED)
        }

    private val loyaltyLastOrderZip = Observable.zip(
        lastOrderMaybe,
        loyaltyMaybe,
        remoteParamsUseCase.getRemoteNumberVisitToBonus()
            .toObservable()
    ) { uiPendingOrder: Optional<UiLastOrder>, loyaltyState: LoyaltyState?, nbToBonus: Int ->
        Triple(uiPendingOrder, loyaltyState, nbToBonus)
    }.subscribeOn(ItmSchedulers.io())
        .observeOn(ItmSchedulers.mainThread())

    fun observeHomeShopAnimations(): Observable<List<ShopAnimation>> {
        return storesManager.observeStoreStatus()
            .replayWhen(shopAnimationRetry)
            .switchMap { (storeStatus, retry) ->
                when (storeStatus) {
                    is StorePresent ->
                        if (storeStatus.store.eCommerceIsAvailable()) {
                            shopAnimationsRepository.getHomeShopAnimations(
                                storeStatus.toStoreOrException().id,
                                retry
                            )
                                .subscribeOn(ItmSchedulers.io())
                                .toObservable()
                                .onErrorReturn { emptyList() }
                        } else {
                            Observable.just(emptyList())
                        }

                    else -> Observable.just(emptyList())
                }
            }
    }

    @StringRes
    private fun getWelcomeMsg(isUserLoggedIn: Boolean): Int =
        when {
            !isUserLoggedIn -> {
                R.string.welcome_home_screen
            }

            else -> {
                val currentHourIn24Format = calendar.get(Calendar.HOUR_OF_DAY)
                if (currentHourIn24Format in 3..18) {
                    R.string.bonjour_home_screen
                } else {
                    R.string.bonsoir_home_screen
                }
            }
        }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()

    fun retryLoyalty(): Unit = loyaltyRetry.onNext(true)

    fun retryPendingOrders(): Unit = lastOrderRetry.onNext(Unit)
    fun retryShopAnimationsLoad(): Unit = shopAnimationRetry.onNext(Unit)
    fun retryNextSlot(): Unit = nextSlotRetry.onNext(Unit)
    fun retryGalleries(): Unit =
        setHomeShopsAndGalleries(true)

    private fun loadLuckyCartBanner(): Observable<Optional<LuckyCartAd>> {
        return observeStore()
            .flatMapSingle {
                if (FeatureFlippingConfig.isLuckyCartHomeEnabled()) {
                    luckyCartUseCase.getLuckyCartAd(
                        PAGE_HOME,
                        null,
                        consentManager.checkVendor(Vendors.Lucky_cart)
                    )
                } else {
                    Single.error(Throwable("Feature off"))
                }
            }.map {
                Optional(it)
            }.onErrorReturn {
                empty()
            }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    private fun observeTGTG(pdv: String): Observable<TGTGLink> {
        return tgtgRepository.getTGTGLinks(pdv)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    private fun loadHomeRemoteItems(): Observable<List<HomeRemoteContainer>> {
        return remoteHomeRowRepo.fetchRemoteHomeRowModel(tagContext.userProperties).map { list ->
            list.mapNotNull {
                when (it.template) {
                    TEMPLATE_HOME_ROW.CARD.value -> {
                        HomeRemoteCardViewModel(it, remoteAssetsRepo, { uri ->
                            if (it.removeOnClick) {
                                viewModelItems.removeAll { viewModel ->
                                    viewModel is HomeRemoteCardViewModel &&
                                        viewModel.remoteRowModel.id == it.id
                                }
                                hideHomeRemoteItem(id = it.id)
                            }
                            goToUrl.value = Pair(uri, it.eventName)
                        })
                    }

                    TEMPLATE_HOME_ROW.BANNER.value -> {
                        HomeRemoteBannerViewModel(it, onCtaClicked = { uri ->
                            goToUrl.value = Pair(uri, null)
                        })
                    }

                    else -> null
                }
            }
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    private fun hideHomeRemoteItem(id: Int) {
        onlinePreferences.hideHomeRemoteRow(id)
    }

    fun observeRemoteActions(): Single<Triple<RemoteActions, String, Boolean>> {
        return storesManager.getStoreOrError()
            .flatMap {
                remoteActionUseCase.execute(it.id)
                    .map { optional ->
                        if (optional.isPresent) {
                            optional.value!!
                        } else {
                            throw NoSuchElementException()
                        }
                    }.map { remoteActions ->
                        Triple(
                            remoteActions,
                            it.fullStoreName,
                            userProfile.getAuthProfile()?.let { true }
                                ?: false
                        )
                    }
            }
            .subscribeOn(ItmSchedulers.io())
    }

    fun observeIncidentPelClosed(): Maybe<Incident> {
        return incidentsUseCase.fetchIncidentByType(PEL)
            .filter { it.statusIncidents == CLOSED }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    fun onStoreChanged() {
        updateStoreDetails = true
    }

    private fun tgtgDisposable(): Disposable {
        return observeStore().filter {
            it is StorePresent
        }.flatMap {
            observeTGTG((it as StorePresent).store.id)
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ tgtgLink ->
                tgtgLink?.let {
                    homeTgTgViewModel.tgtgLink.set(it)
                }
            }, {
                homeTgTgViewModel.tgtgLink.set(null)
            })
    }

    private fun setShopAnimation() {
        homeShopAnimationDisposable.clear()
        homeShopAnimationDisposable += observeHomeShopAnimations()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ animations ->
                if (animations.isEmpty()) {
                    viewModelItems.removeAll { it is HomeShopAnimationsViewModel }
                } else {
                    val index = if (FeatureFlippingConfig.isGasStationHomeEnabled()) {
                        viewModelItems.size - 1
                    } else {
                        viewModelItems.size
                    }
                    viewModelItems.add(
                        index,
                        HomeShopAnimationsViewModel(
                            animations,
                            object : HomeShopAnimationsListener {
                                override fun onGotoUrl(url: String) {
                                    goToUrl.value = Pair(Uri.parse(url), null)
                                }

                                override fun onGotoShop(shopId: String) {
                                    goToShop.value = shopId
                                }
                            }
                        )
                    )
                }
            }, {
                viewModelItems.removeAll { it is HomeShopAnimationsViewModel }
            })
    }

    private fun setupQuadriptique() {
        if (FeatureFlippingConfig.isQuadriptiqueHelenaEnabled()) {
            viewModelScope.launch {
                storesManager.observeStoreStatusSafe()
                    .distinctUntilChanged()
                    .asFlow()
                    .flowOn(Dispatchers.IO)
                    .conflate()
                    .collect {
                        val storeStatus = it.safeGet()
                        if (storeStatus != null && storeStatus.store.eCommerceIsAvailable()) {
                            val quadriptique = retailMediaUseCase.fetchAdsQuadriptiqueHome(
                                RetailMediaRequest(placementID = BannerConfig.getHomePlacementId()),
                                storeStatus.store.id
                            )
                            quadriptique?.let {
                                quadriptiqueViewModel = QuadriptiqueViewModel(
                                    quadriptique = quadriptique,
                                    shoppingCart,
                                    productListener = this@HomeViewModel,
                                    onlinePreferences = onlinePreferences,
                                    androidResources = androidResources,
                                    tagManager = tagManager,
                                    retailFormatInteractionListener = object :
                                        RetailFormatInteractionListener {
                                        override fun onRedirectionClicked(shopId: String) {
                                            goToShop.value = shopId
                                        }
                                    }
                                )
                                viewModelItems.removeAll { viewModel ->
                                    viewModel is QuadriptiqueViewModel
                                }
                                if (viewModelItems.size >= QUADRIPTIQUE_HOME_POSITION + 1) {
                                    viewModelItems.add(
                                        QUADRIPTIQUE_HOME_POSITION,
                                        quadriptiqueViewModel
                                    )
                                } else {
                                    viewModelItems.add(quadriptiqueViewModel)
                                }
                            }
                        } else {
                            viewModelItems.removeAll { viewModel ->
                                viewModel is QuadriptiqueViewModel
                            }
                        }
                    }
            }
        }
    }

    private fun addRemoteRows(): Disposable {
        remoteEditoDisposables.clear()
        return loadHomeRemoteItems()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ list ->
                viewModelItems.removeAll { it is HomeRemoteContainer }
                list.forEach {
                    val index = it.remoteRowModel.position.index
                    val gravity = it.remoteRowModel.position.from
                    val currentSize = viewModelItems.size

                    when (gravity) {
                        FROM_GRAVITY_REMOTE.FROM_BOTTOM.key -> {
                            if (currentSize - index > 0) {
                                viewModelItems.add(index = currentSize - index, it)
                            } else {
                                viewModelItems.add(it)
                            }
                        }

                        FROM_GRAVITY_REMOTE.FROM_TOP.key -> {
                            if (index < currentSize) {
                                viewModelItems.add(index = index, it)
                            } else {
                                viewModelItems.add(it)
                            }
                        }
                    }
                }
            }, {
                Timber.e(it.toString())
            })
    }

    private fun setHomeShopsAndGalleries(force: Boolean) {
        homeShopsDisposables.clear()
        homeShopsDisposables += getHomeGalleriesInteractor.execute(force)
            .map {
                _homePromotionSliderState.update { homePromotionSliderState ->
                    homePromotionSliderEmptyState(homePromotionSliderState.isVisible)
                }
                it
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ homeGalleries ->
                this.homeGalleries.setGalleries(homeGalleries.homeGallery?.shops)
                homePromoShopsViewModel.setHomeShops(homeGalleries.promoGallery?.shops)
                homeGalleries.promoGallery?.shops?.let { homeShops ->
                    if (homeShops.isNotEmpty()) {
                        _homePromotionSliderState.update {
                            it.copy(
                                homeShops = homeShops,
                                selectedHomeShopId = homeShops.firstOrNull()?.shopId,
                                productList = emptyList(),
                                loading = true,
                                error = null
                            )
                        }
                    } else {
                        _homePromotionSliderState.update {
                            homePromotionSliderEmptyState(
                                it.isVisible
                            )
                        }
                    }
                } ?: kotlin.run {
                    _homePromotionSliderState.update { homePromotionSliderEmptyState(it.isVisible) }
                }
            }, { throwable ->
                Timber.e(throwable.toString())
                homeGalleries.setGalleries(null)
                homePromoShopsViewModel.setHomeShops(null)
                _homePromotionSliderState.update { homePromotionSliderEmptyState(it.isVisible) }
            })
    }

    private fun fetchHomeShopProductList(shopId: String) {
        _homePromotionSliderState.update {
            it.copy(loading = true, productList = emptyList(), error = null)
        }
        fetchHomeShopProductListJob?.cancel()
        fetchHomeShopProductListJob = viewModelScope.launch {
            withContext(backgroundDispatcher) {
                val isAddToShoppingCartAllowed = onlinePreferences.getAccount() != null
                getHomeGalleriesInteractor.getHomeShopByShopId(shopId)
                    .onSuccess { shop ->
                        withContext(uiDispatcher) {
                            _homePromotionSliderState.update {
                                it.copy(
                                    productList = shop.defaultCategoryProducts
                                        .filter { it.isAvailable }
                                        .take(SIZE_OF_PRODUCT_SHOP_SLIDER)
                                        .map { product ->
                                            val shoppingCartItem =
                                                shoppingCart[product.getIdProduct()]
                                            product.toCellModel(
                                                item = shoppingCartItem,
                                                locale = countryLocale,
                                                resources = androidResources
                                            )
                                        },
                                    loading = false,
                                    isAddToShoListAllowed = isAddToShoppingCartAllowed,
                                    error = null
                                )
                            }
                        }
                    }.onFailure { throwable ->
                        if (throwable !is CancellationException) {
                            _homePromotionSliderState.update {
                                it.copy(
                                    loading = false,
                                    productList = emptyList(),
                                    error = throwable.takeIf { it !is ServiceNotFoundException }
                                )
                            }
                        }
                    }
            }
        }
    }

    fun retryFetchHomeShopProductList() {
        _homePromotionSliderState.value.selectedHomeShopId?.let {
            fetchHomeShopProductList(it)
        }
    }

    fun tagEcommerceConsumerPromotionProductSelection(product: Product) {
        viewModelScope.launch(backgroundDispatcher) {
            val index = currentPromotionProducts.value.indexOfFirst {
                val key = it.itemId ?: it.idProduit
                key == (product.itemId ?: product.idProduit)
            }.takeUnless { it == -1 } ?: 0
            tagManager.tagEcommerceConsumerPromotionProductSelection(product, index)
        }
    }

    fun tagEcommerceConsumerPromotionProductImpression(
        products: List<CellProductModel>,
        shoppingCart: ShoppingCart
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            tagManager.tagEcommerceConsumerPromotionProductImpression(
                products = products.map { it.product },
                shoppingCart = shoppingCart
            )
        }
    }

    fun onRemoteConfigSynced() {
        addRemoteRows()
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        uiLifeCycleDisposable.clear()
        remoteEditoDisposables.clear()
        homeShopsDisposables.clear()
        homeShopAnimationDisposable.clear()
        quadriptiqueViewModel?.dispose()
    }

    override fun onShoppingCartClick(model: CellProductModel, auctionId: String?) {
        onAddToShoppingCart.value = Triple(model, false, auctionId)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, auctionId: String?) {
        onAddToShoppingCart.value = Triple(model, true, auctionId)
    }

    override fun onAddToFavouriteListClick(product: Product) {
        onAddToShoppingList.value = product
    }

    override fun onRecommendationClick(product: Product) {
        // nothing to do
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel
    ) {
        onShowProductDetails.value = productItemViewModel.cellModel.product
    }
}

interface HomeItemViewModel : AutobindedViewModel {
    val key: HomeItems

    @Keep
    sealed class HomeItems(val position: Int) {
        companion object {
            const val PROMO_SHOPS_POSITION = 0
            const val GALLERIES_POSITION = 1
            const val GAS_PRICES_POSITION = 2
        }

        object PromoShops : HomeItems(PROMO_SHOPS_POSITION)
        object Gallerie : HomeItems(GALLERIES_POSITION)
        object GasPrices : HomeItems(GAS_PRICES_POSITION)
    }
}
