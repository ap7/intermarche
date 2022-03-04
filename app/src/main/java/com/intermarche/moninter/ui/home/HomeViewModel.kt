package com.intermarche.moninter.ui.home

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.viewModelScope
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.advertisement.LUCKY_CART_PAGE_TYPE.PAGE_HOME
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.KeyHomeItems
import com.intermarche.moninter.domain.home.KeyHomeItems.SHOPANIMATION
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.incidents.Incident
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.CLOSED
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.INELIGIBLE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CANCELED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CONTACT_STORE
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DELIVERED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DENIED
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.remoteActions.RemoteActionUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActions
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.FROM_GRAVITY_REMOTE
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.TEMPLATE_HOME_ROW
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.getStoreMessageHome
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.replayWhen
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.criteo.FlagShipBannerClickListener
import com.intermarche.moninter.ui.criteo.FlagshipViewModel
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.home.v2.HomeRemoteBannerViewModel
import com.intermarche.moninter.ui.home.v2.HomeRemoteCardViewModel
import com.intermarche.moninter.ui.home.v2.HomeRemoteContainer
import com.intermarche.moninter.ui.home.v2.HomeUniversesViewModel
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeGasPricesViewModel
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsViewModel
import com.intermarche.moninter.ui.home.view.HomeTgTgViewModel
import com.intermarche.moninter.ui.home.view.LoyaltyHomeViewModel
import com.intermarche.moninter.ui.home.view.ProspectusesHomeViewModel
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.QUADRIPTIQUE_HOME_POSITION
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.SingleSource
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.asFlow
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

private const val DaysInWeek = 7L

@Suppress("LongParameterList", "LargeClass", "TooManyFunctions")
class HomeViewModel(
    shoppingCart: ShoppingCart,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val shopAnimationsRepository: ShopAnimationsRepository,
    private val orderPlacedRepository: OrdersPlacedRepository,
    private val loyaltyRepository: LoyaltyRepository,
    private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
    private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
    private val getUserVoucherInteractor: GetUserVouchersInteractor,
    private val getUniversesUseCase: GetUniversesUseCase,
    userSession: UserSession,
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
    override val remoteParamsUseCase: RemoteParamsUseCase,
    val incidentsUseCase: IncidentsUseCase,
    val productSearchRepository: ProductSearchRepository,
    val tagManager: TagManager,
    val retailMediaUseCase: RetailMediaUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase),
    LifecycleObserver,
    ProductRegularListener,
    QuadriptiqueListener {

    val viewModelItems: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val disposables = CompositeDisposable()
    val remoteEditoDisposables = CompositeDisposable()
    val goToProspectus: MutableLiveData<Pair<UiHomeProspectus, Int>> =
        MutableLiveData<Pair<UiHomeProspectus, Int>>()
    val onAddToShoppingCart: MutableLiveData<Triple<CellProductModel, StoFormat?, Boolean>> =
        MutableLiveData()
    val onShowProductDetails: MutableLiveData<Pair<ProductItemViewModel, StoFormat?>> =
        MutableLiveData()
    val onAddToShoppingList: MutableLiveData<Product> = MutableLiveData()
    val goToADOption: MutableLiveData<Pair<String, StoFormatOptionType>> = MutableLiveData()
    val goToUrl: MutableLiveData<Pair<Uri, String?>> = MutableLiveData()
    val goToShop: MutableLiveData<String> = MutableLiveData()
    val luckyCartAd: MutableLiveData<LuckyCartAd?> = MutableLiveData()
    val sendQuadriptiqueImpression: LiveEvent<RetailMediaAd> = LiveEvent()
    private val luckyCartCompositeDisposable = CompositeDisposable()

    private val prospectusesRetry = PublishSubject.create<Unit>()
    private val loyaltyRetry = BehaviorSubject.create<Boolean>()
    private val lastOrderRetry = BehaviorSubject.createDefault(Unit)
    private val shopAnimationRetry = PublishSubject.create<Unit>()
    private var updateStoreDetails: Boolean = true

    var isRearranging = false
    val loyaltyHomeViewModel by lazy { LoyaltyHomeViewModel() }
    val prospectusesHomeViewModel by lazy {
        ProspectusesHomeViewModel(
            onProspectusSelected = goToProspectus,
            onRetryProspectusSelected = { retryProspectusesLoad() }
        )
    }

    var quadriptiqueViewModel: QuadriptiqueViewModel? = null
    val searchTextMode: ObservableBoolean = ObservableBoolean(false)
    val scanOnly: ObservableBoolean = ObservableBoolean(false)
    val searchAvailable: ObservableBoolean = ObservableBoolean(false)

    val flagshipViewModel = FlagshipViewModel(
        shoppingCart = shoppingCart,
        storesManager = storesManager,
        productSearchRepository = productSearchRepository,
        resources = androidResources,
        productListener = object : ProductRegularListener {
            override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
                onAddToShoppingCart.value = Triple(model, stoFormat, false)
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                stoFormat: StoFormat?
            ) {
                onAddToShoppingCart.value = Triple(model, stoFormat, true)
            }

            override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
            }

            override fun onRecommendationClick(product: Product) {
            }

            override fun onShowDetails(
                productItemViewModel: ProductItemViewModel,
                productCellLayout: ViewGroup,
                stoFormat: StoFormat?
            ) {
                onShowProductDetails.value = Pair(productItemViewModel, stoFormat)
            }
        },
        flagShipBannerClickListener = object : FlagShipBannerClickListener {
            override fun onFlagShipBannerClick(
                optionValue: String,
                stoFormatOptionType: StoFormatOptionType
            ) {
                goToADOption.value = Pair(optionValue, stoFormatOptionType)
            }
        },
        tagManager = tagManager
    )

    val vouchers by lazy {
        LoyaltyDownloadableVouchersViewModel(getUserVoucherInteractor)
    }

    val homeUniversesViewModel by lazy {
        HomeUniversesViewModel(
            getUniverses = getUniversesUseCase,
            getDynamicUiUseCase = getDynamicUiUseCase
        )
    }
    val homeGalleries by lazy {
        HomeGalleryViewModel(getHomeGalleriesInteractor)
    }
    val homeTgTgViewModel by lazy {
        HomeTgTgViewModel { url ->
            goToUrl.value = Pair(Uri.parse(url), null)
        }
    }

    val gasPricesViewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

    fun shopAnimations(animations: List<ShopAnimation>, listener: HomeShopAnimationsListener) =
        HomeShopAnimationsViewModel(animations, listener)

    fun observeSearchType(): Observable<SearchType> = observeSearchType(storesManager)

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

    fun observeProspectuses(): Observable<State<List<UiHomeProspectus>>> =
        storesManager.observeStoreStatus()
            .distinctUntilChanged()
            .replayWhen(prospectusesRetry)
            .switchMap { (storeStatus, force) ->
                when (storeStatus) {
                    is StorePresent -> prospectusProviderUseCase.getHomeProspectuses(
                        storeStatus.toStoreOrException().storeCode
                            ?: storeStatus.toStoreOrException().id,
                        force
                    )
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .map { list ->
                            list.map { prospectus ->
                                prospectus.toUiHomeProspectus(
                                    androidResources
                                )
                            }.toState()
                        }
                        .toObservable()
                        .startWith(loading())
                        .onErrorResumeNext { t: Throwable -> Observable.just(t.toState()) }
                    else -> Observable.just(State.Error(StoreStatusException(storeStatus)))
                }
            }

    fun observeLastOrder(): Observable<Optional<UiLastOrder>> {
        return lastOrderRetry.flatMap {
            if (userSession.isSignedIn()) {
                orderPlacedRepository.placedOrders(
                    accountId = userProfile.getAuthProfile()!!.accountId,
                    withOnGoing = true,
                    withFulfilled = true,
                    withProductDetails = true,
                    withStoreDetails = true,
                    withBillingAddress = false,
                    resultCount = 1,
                    storeId = userLocalStoreRepository.getLocalStore()?.id
                        ?: ""
                )
                    .subscribeOn(ItmSchedulers.io())
                    .flatMap { orderList ->
                        val singleSource: SingleSource<out Optional<UiLastOrder>> =
                            (
                                orderList.firstOrNull()?.let { order ->
                                    Single.create {
                                        it.onSuccess(
                                            Optional(
                                                order.toUiLastOrder(
                                                    androidResources,
                                                    userProfile.getAccount()?.firstName,
                                                    remoteOrderStatusConfig = remoteOrderStatusConfigUseCase.remoteOrderStatusConfig
                                                )
                                            )
                                        )
                                    }
                                }
                                    ?: Single.create<Optional<UiLastOrder>> { it.onSuccess(Optional()) }
                                )
                        singleSource
                    }
            } else {
                Single.create { it.onSuccess(Optional()) }
            }
                .toObservable()
        }
    }

    sealed class SingleEvent {
        data class TagStickersBalance(val sitckersBalance: List<LoyaltyState.StickersBalance>) :
            SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    fun refreshData(storeStatus: StoreStatus) {
        disposables += loyaltyLastOrderZip.subscribe({ (uiLastOrder, loyaltyState, _) ->
            loyaltyState?.infos?.stickersBalances?.let { stickersBalances ->
                _singleEvent.tryEmit(SingleEvent.TagStickersBalance(stickersBalances))
            }

            if (uiLastOrder.isPresent) {
                disposables += remoteParamsUseCase.getRemoteRedoOrderDaysNumber()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe { daysNumber, throwable ->
                        _state.value = _state.value.copy(
                            isRedoOrder = doShowRedoOrderSection(
                                uiLastOrder.get().order,
                                if (throwable == null) daysNumber else DaysInWeek
                            ),
                            isRedoOrderNewFeatureVisible = userProfile.isRedoOrderNewFeatureVisible(),
                            orderInfo = uiLastOrder.get()
                        )
                    }
            } else {
                _state.value = _state.value.copy(
                    isRedoOrder = null,
                    orderInfo = null,
                )
            }
        }, {
            Timber.e(it.toString())
            CrashlyticsExceptionReporter.reportNotFatalException(
                it,
                "${HomeActivity::class.java.simpleName}OnResume"
            )
        })

        _state.value = _state.value.copy(
            store = (storeStatus as? StorePresent)?.store,
            storeMessage = storeStatus.getStoreMessageHome()
        )
        fetchNextTimeSlot()
    }

    private fun fetchNextTimeSlot() {
        viewModelScope.launch(Dispatchers.IO) {
            val nextTimeSlots = storeNextTimeSlotInteractor.getNextTimeSlots()
            _state.value = _state.value.copy(
                driveTimeSlot = nextTimeSlots.firstOrNull {
                    it.accessMode != Store.AccessMode.SHIPPING
                },
                ladTimeSlot = nextTimeSlots.firstOrNull {
                    it.accessMode == Store.AccessMode.SHIPPING
                }
            )
        }
    }

    fun observeLoyalty(): Observable<LoyaltyState?> {

        return loyaltyRetry.flatMap { force ->

            userProfile.observeAccount()
                .subscribeOn(ItmSchedulers.io())
                .flatMap { account ->
                    when {
                        !account.isPresent -> Observable.just(LoyaltyState(null, NOT_CONNECTED))
                        account.get().isPro -> Observable.just(LoyaltyState(null, INELIGIBLE))
                        account.get().loyaltyCard == null -> Observable.just(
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
                            ).toObservable()
                        }
                    }
                }
                .doOnNext {
                    if (it.status == OK) {
                        vouchers.load(force)
                    }
                }
        }.doOnSubscribe { loyaltyRetry.onNext(false) }
    }

    private val lastOrderMaybe = observeLastOrder()
        .subscribeOn(ItmSchedulers.io())
        .observeOn(ItmSchedulers.mainThread())
        .onErrorReturn {
            Timber.e(it)
            empty()
        }

    val loyaltyMaybe = observeLoyalty()
        .subscribeOn(ItmSchedulers.io())
        .observeOn(ItmSchedulers.mainThread())
        .onErrorReturn {
            Timber.e(it)
            LoyaltyState(null, NOT_CONNECTED)
        }

    val loyaltyLastOrderZip = Observable.zip(
        lastOrderMaybe,
        loyaltyMaybe,
        remoteParamsUseCase.getRemoteNumberVisitToBonus().toObservable()
    ) { uiPendingOrder: Optional<UiLastOrder>, loyaltyState: LoyaltyState?, nbToBonus: Int ->
        Triple(uiPendingOrder, loyaltyState, nbToBonus)
    }.doOnNext {
        val lastOrder = it.first
        val loyaltyState = it.second
        loyaltyHomeViewModel.numberVisitToBonus = it.third
        if (FeatureFlippingConfig.isOptimFidEnabled()) {
            loyaltyHomeViewModel.handleLoyaltyStateOptimFidOn(loyaltyState)
        } else {
            loyaltyHomeViewModel.handleLoyaltyStateLegacy(
                loyaltyState,
                userFirstName,
                !lastOrder.isPresent
            )
        }
    }

    fun doShowRedoOrderSection(orderPlaced: OrderPlaced, numberOfDays: Long): Boolean {
        if (!FeatureFlippingConfig.isCoursesMinuteEnabled()) return false

        val nowDate = ZonedDateTime.now()
        return when (orderPlaced.status) {
            DELIVERED -> nowDate.isAfter(orderPlaced.deliveryDateTime?.plusDays(numberOfDays))
            CANCELED -> nowDate.isAfter(orderPlaced.cancellationDateTime?.plusDays(numberOfDays))
            DENIED, CONTACT_STORE -> nowDate.isAfter(
                (
                    orderPlaced.cancellationDateTime
                        ?: orderPlaced.creationDateTime
                    ).plusDays(numberOfDays)
            )
            else -> false
        }
    }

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

    fun getWelcomeMsg(userName: String?, context: Context, currentTime: Calendar): String {
        var msgTime = ""
        val currentHourIn24Format = currentTime.get(Calendar.HOUR_OF_DAY)
        if (currentHourIn24Format in 3..18) {
            msgTime = context.getString(R.string.bonjour_home_screen)
        } else {
            msgTime = context.getString(R.string.bonsoir_home_screen)
        }
        userName?.let { return "$msgTime $it" }
        return msgTime
    }

    val userFirstName: String?
        get() = userProfile.getAccount()?.firstName

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()

    fun retryProspectusesLoad(): Unit = prospectusesRetry.onNext(Unit)
    fun retryLoyalty(): Unit = loyaltyRetry.onNext(true)
    fun retryPendingOrders(): Unit = lastOrderRetry.onNext(Unit)
    fun retryShopAnimationsLoad(): Unit = shopAnimationRetry.onNext(Unit)
    fun retryGalleries(forceLoad: Boolean = true): Unit =
        homeGalleries.loadGalleries(forceLoad = forceLoad)

    fun loadLuckyCartBanner() {
        luckyCartCompositeDisposable.clear()
        luckyCartCompositeDisposable += luckyCartUseCase.getLuckyCartAd(PAGE_HOME, null)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                luckyCartAd.value = it
            }, {
                luckyCartAd.value = null
            })
    }

    fun observeTgt(pdv: String): Observable<TGTGLink> {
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
                                    viewModel is
                                    HomeRemoteCardViewModel &&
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

    fun hideHomeRemoteItem(id: Int) {
        onlinePreferences.hideHomeRemoteRow(id)
    }

    fun loadHomeHeaderImage(): Observable<Uri> {
        return loadRemoteAsset("home/header.png")
    }

    fun loadRemoteAsset(path: String): Observable<Uri> {
        return remoteAssetsRepo.fetchRemoteAsset(path)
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

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    @Suppress("ComplexMethod", "LongMethod")
    fun onCreate() {
        disposables += observeStore().flatMap {
            if (it is StorePresent) observeTgt(it.store.id) else Observable.error(
                StoreStatusException(it)
            )
        }.subscribe({ tgtgLink ->
            tgtgLink?.let {
                homeTgTgViewModel.tgtgLink.set(it)
            }
        }, { error ->
            homeTgTgViewModel.tgtgLink.set(null)
        })

        disposables += HomeCustomisation.onChange.subscribe({
            isRearranging = true
            val localViewItems = mutableListOf(
                loyaltyHomeViewModel,
                gasPricesViewModel,
                prospectusesHomeViewModel,
                homeUniversesViewModel,
                homeGalleries
            )
            val ordinateItems = mutableListOf<AutobindedViewModel>()

            HomeCustomisation.items.forEach { item ->
                localViewItems.firstOrNull { it.keyCustomisation == item }?.let {
                    ordinateItems.add(it)
                }
            }
            if (!viewModelItems.isEmpty()) viewModelItems.clear()
            viewModelItems.addAll(ordinateItems)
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
                                    RetailMediaRequest(
                                        placementID =
                                        if (BuildConfig.DEBUG) BannerConfig.HOME_PLACEMENT_ID_DEBUG
                                        else BannerConfig.HOME_PLACEMENT_ID_RELEASE
                                    ),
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
                                        retailFormatInteractionListener = this@HomeViewModel
                                    )
                                    viewModelItems.removeAll { viewModel -> viewModel is QuadriptiqueViewModel }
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
                                viewModelItems.removeAll { viewModel -> viewModel is QuadriptiqueViewModel }
                            }
                        }
                }
            }

            homeGalleries.loadGalleries()
            homeUniversesViewModel.setHomeUniverse(onSuccessHomeGalleries = {
                homeGalleries.onSuccess(it)
            }, onFailureHomeGalleries = {
                homeGalleries.onError(it)
            })
            disposables += observeProspectuses()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    { state ->
                        when {
                            state.success -> prospectusesHomeViewModel.bindProspectuses(state.asSuccess().data)
                            state.loading -> prospectusesHomeViewModel.onLoading()
                            state.error -> prospectusesHomeViewModel.onError()
                        }
                    },
                    { error ->
                        Timber.e(error)
                    }
                )
            disposables += observeHomeShopAnimations()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ animations ->
                    if (animations.isEmpty()) {
                        viewModelItems.removeAll { it is HomeShopAnimationsViewModel }
                    } else {
                        viewModelItems.add(
                            HomeCustomisation.items.indexOf(SHOPANIMATION),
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

            remoteEditoDisposables += addRemoteRows()
        }, {
            Timber.e(it.toString())
        })
    }

    private fun addRemoteRows(): Disposable {
        remoteEditoDisposables.clear()
        return loadHomeRemoteItems().subscribe({ list ->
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
            isRearranging = false
        }, {
            Timber.e(it.toString())
        })
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onResume() {
        gasPricesViewModel.onResume()
    }

    fun onRemoteConfigSynced() {
        if (!isRearranging) {
            addRemoteRows()
        }
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        remoteEditoDisposables.clear()
        luckyCartCompositeDisposable.clear()
        quadriptiqueViewModel?.dispose()
    }

    override fun onQuadriptiqueShowed(retailMediaAd: RetailMediaAd) {
        sendQuadriptiqueImpression.pushEvent(retailMediaAd)
    }

    override fun onRedirectionClicked(shopId: String) {
        goToShop.value = shopId
    }

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        onAddToShoppingCart.value = Triple(model, stoFormat, false)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        onAddToShoppingCart.value = Triple(model, stoFormat, true)
    }

    override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
        onAddToShoppingList.value = product
    }

    override fun onRecommendationClick(product: Product) {
        // nothing to do
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        productCellLayout: ViewGroup,
        stoFormat: StoFormat?
    ) {
        onShowProductDetails.value = Pair(productItemViewModel, stoFormat)
    }
}

interface HomeItemViewModel : AutobindedViewModel {
    val keyCustomisation: KeyHomeItems
}
