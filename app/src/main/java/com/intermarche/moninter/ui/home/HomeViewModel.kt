package com.intermarche.moninter.ui.home

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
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
import com.intermarche.moninter.domain.remoteActions.RemoteActionUseCase
import com.intermarche.moninter.domain.remoteActions.RemoteActions
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.replayWhen
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeGasPricesViewModel
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsViewModel
import com.intermarche.moninter.ui.home.view.LoyaltyHomeViewModel
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Calendar

class HomeViewModel(shoppingCart: ShoppingCart,
                    private val userProfile: UserProfile,
                    private val storesManager: UserStoresManager,
                    private val prospectusProviderUseCase: ProspectusProviderUseCase,
                    private val shopAnimationsRepository: ShopAnimationsRepository,
                    private val orderPlacedRepository: OrdersPlacedRepository,
                    private val loyaltyRepository: LoyaltyRepository,
                    private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                    private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
                    private val getUserVoucherInteractor: GetUserVouchersInteractor,
                    userSession: UserSession,
                    private val syncAccountInteractor: SyncAccountInteractor,
                    private val androidResources: AndroidResources,
                    private val userLocalStoreRepository: UserLocalStoreRepository,
                    private val tgtgRepository: TGTGRepository,
                    val adsFactory: AdsFactory,
                    tagContext: TagContext,
                    val onlinePreferences: OnlinePreferences,
                    val remoteHomeRowRepo: RemoteHomeRowRepo,
                    val remoteAssetsRepo: RemoteAssetsRepo,
                    val remoteActionUseCase: RemoteActionUseCase,
                    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
                    gasStationUseCase: GasStationUseCase,
                    getDynamicUiUseCase: GetDynamicUiUseCase,
                    override val remoteParamsUseCase: RemoteParamsUseCase,
                    val incidentsUseCase: IncidentsUseCase
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext, remoteParamsUseCase), LifecycleObserver {

    private val prospectusesRetry = PublishSubject.create<Unit>()
    private val nextSlotsRetry = PublishSubject.create<Unit>()
    private val loyaltyRetry = BehaviorSubject.create<Boolean>()
    private val lastOrderRetry = BehaviorSubject.createDefault(Unit)
    private val shopAnimationRetry = PublishSubject.create<Unit>()
    private val storeRetry = PublishSubject.create<Unit>()
    private var updateStoreDetails: Boolean = true
    val loyaltyHomeViewModel = LoyaltyHomeViewModel()

    val searchTextMode: ObservableBoolean = ObservableBoolean(false)
    val scanOnly: ObservableBoolean = ObservableBoolean(false)
    val searchAvailable: ObservableBoolean = ObservableBoolean(false)

    val vouchers by lazy {
        LoyaltyDownloadableVouchersViewModel(getUserVoucherInteractor)
    }

    val homeGalleries by lazy {
        HomeGalleryViewModel(getHomeGalleriesInteractor)
    }

    val gasPricesViewModel = HomeGasPricesViewModel(gasStationUseCase, getDynamicUiUseCase)

    fun shopAnimations(animations: List<ShopAnimation>, listener: HomeShopAnimationsListener) = HomeShopAnimationsViewModel(animations, listener)


    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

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

    fun observeProspectuses(): Observable<State<List<UiHomeProspectus>>> = storesManager.observeStoreStatus()
            .replayWhen(prospectusesRetry)
            .switchMap { (storeStatus, force) ->
                when (storeStatus) {
                    is StorePresent -> prospectusProviderUseCase.getHomeProspectuses(storeStatus.toStoreOrException().id, force)
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .map { list -> list.map { prospectus -> prospectus.toUiHomeProspectus(androidResources) }.toState() }
                            .toObservable()
                            .startWith(loading())
                            .onErrorResumeNext { t: Throwable -> Observable.just(t.toState()) }
                    else -> Observable.just(State.Error(StoreStatusException(storeStatus)))
                }
            }


    fun observeLastOrder(): Observable<Optional<UiLastOrder>> {
        return lastOrderRetry.flatMap {
            if (userSession.isSignedIn()) {
                orderPlacedRepository.placedOrders(accountId = userProfile.getAuthProfile()!!.accountId,
                                                   withOnGoing = true,
                                                   withFulfilled = true,
                                                   withProductDetails = true,
                                                   withStoreDetails = true,
                                                   withBillingAddress = false,
                                                   resultCount = 1,
                                                   storeId = userLocalStoreRepository.getLocalStore()?.id
                                                           ?: "")
                        .subscribeOn(ItmSchedulers.io())
                        .flatMap { orderList ->
                            orderList.firstOrNull()?.let { order ->
                                Single.create<Optional<UiLastOrder>> {
                                    it.onSuccess(Optional(order.toUiLastOrder(androidResources, userProfile.getAccount()?.firstName, remoteOrderStatusConfig = remoteOrderStatusConfigUseCase.remoteOrderStatusConfig)))
                                }
                            }
                                    ?: Single.create<Optional<UiLastOrder>> { it.onSuccess(Optional()) }
                        }
            } else {
                Single.create<Optional<UiLastOrder>> { it.onSuccess(Optional()) }
            }
                    .toObservable()
        }
    }

    fun observeStoreNextTimeSlot(): Observable<List<NextTimeSlot>> {
        return storeNextTimeSlotInteractor.execute(nextSlotsRetry)
    }

    fun observeLoyalty(): Observable<LoyaltyState?> {

        return loyaltyRetry.flatMap { force ->

            userProfile.observeAccount()
                    .subscribeOn(ItmSchedulers.io())
                    .flatMap { account ->
                        when {
                            !account.isPresent -> Observable.just(LoyaltyState(null, NOT_CONNECTED))
                            account.get().isPro -> Observable.just(LoyaltyState(null, INELIGIBLE))
                            account.get().loyaltyCard == null -> Observable.just(LoyaltyState(null, NO_LOYALTY))
                            else -> account.get().toLoyaltyIdentifiers().let {
                                loyaltyRepository.getLoyaltyInfos(
                                        loyaltyIdentifiers = it!!,
                                        dateTime = ZonedDateTime.now(),
                                        forceLoad = force).toObservable()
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

    fun isRedoOrderNewFeatureVisible() = userProfile.isRedoOrderNewFeatureVisible()


    val loyaltyMaybe = observeLoyalty()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .onErrorReturn {
                Timber.e(it)
                LoyaltyState(null, NOT_CONNECTED)
            }

    val loyaltyLastOrderZip = Observable.zip(lastOrderMaybe,
                                             loyaltyMaybe,
                                             remoteParamsUseCase.getRemoteNumberVisitToBonus().toObservable(),
                                             { uiPendingOrder: Optional<UiLastOrder>, loyaltyState: LoyaltyState?, nbToBonus: Int ->
                                                    Triple(uiPendingOrder, loyaltyState, nbToBonus)
                                                }
    ).doOnNext {
        val lastOrder = it.first
        val loyaltyState = it.second
        loyaltyHomeViewModel.numberVisitToBonus = it.third
        if (FeatureFlippingConfig.isOptimFidEnabled()) {
            loyaltyHomeViewModel.handleLoyaltyStateOptimFidOn(loyaltyState)
        } else {
            loyaltyHomeViewModel.handleLoyaltyStateLegacy(loyaltyState, userFirstName, !lastOrder.isPresent)
        }
    }

    fun doShowRedoOrderSection(orderPlaced: OrderPlaced, numberOfDays: Long): Boolean {
        val nowDate = ZonedDateTime.now()
        return when (orderPlaced.status) {
            DELIVERED -> nowDate.isAfter(orderPlaced.deliveryDateTime?.plusDays(numberOfDays))
            CANCELED -> nowDate.isAfter(orderPlaced.cancellationDateTime?.plusDays(numberOfDays))
            DENIED, CONTACT_STORE -> nowDate.isAfter((orderPlaced.cancellationDateTime ?: orderPlaced.creationDateTime).plusDays(numberOfDays))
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
                                shopAnimationsRepository.getHomeShopAnimations(storeStatus.toStoreOrException().id, retry)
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
    fun retryNextSlots(): Unit = nextSlotsRetry.onNext(Unit)
    fun retryLoyalty(): Unit = loyaltyRetry.onNext(true)
    fun retryPendingOrders(): Unit = lastOrderRetry.onNext(Unit)
    fun retryShopAnimationsLoad(): Unit = shopAnimationRetry.onNext(Unit)
    fun retryStoreLoad(): Unit = storeRetry.onNext(Unit)
    fun retryGalleries(onSuccessListener: ((HomeGalleries) -> Unit)?, forceLoad: Boolean = true): Unit = homeGalleries.loadGalleries(onSuccessListener = onSuccessListener, forceLoad = forceLoad)

    var previousLuckyCartParams: Bundle? = null

    fun loadLuckyCartBanner(pdvId: String? = null): Single<Banner> {
        adsFactory.clear(LUCKY_CART)
        return adsFactory.loadBanner(LUCKY_CART, Bundle().apply {
            pdvId?.let {
                putString(AdsFactory.KEY_PDV_ID, it)
                putString(AdsFactory.KEY_PAGE, AdsEmplacements.PAGE_HOME)
                previousLuckyCartParams = this
            } ?: previousLuckyCartParams?.let {
                putAll(it)
            }
        })
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun observeTgt(pdv: String): Observable<TGTGLink> {
        return tgtgRepository.getTGTGLinks(pdv)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun loadHomeRemoteItems(): Observable<List<HomeRemoteRowModel>> {
        return remoteHomeRowRepo.fetchRemoteHomeRowModel(tagContext.userProperties)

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
                                    throw  NoSuchElementException()
                                }
                            }.map { remoteActions ->
                                Triple(remoteActions, it.fullStoreName, userProfile.getAuthProfile()?.let { true }
                                        ?: false)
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

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onResume() {
        gasPricesViewModel.onResume()
    }

    override fun onCleared() {
        super.onCleared()
        gasPricesViewModel.onCleared()
    }

}
