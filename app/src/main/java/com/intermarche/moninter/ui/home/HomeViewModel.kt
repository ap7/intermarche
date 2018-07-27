package com.intermarche.moninter.ui.home

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.nearestPickupTimeOrder
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetHomeShopsUseCase
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.toState
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val userProfile: UserProfile,
                    private val storesManager: UserStoresManager,
                    private val prospectusRepository: ProspectusRepository,
                    private val orderPlacedRepository: OrdersPlacedRepository,
                    private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                    private val getHomeShopsUseCase: GetHomeShopsUseCase,
                    private val userSession: UserSession,
                    private val syncAccountInteractor: SyncAccountInteractor,
                    private val androidResources: AndroidResources) {

    private val prospectusesRetry = BehaviorSubject.createDefault(Unit)
    private val shopsRetry = BehaviorSubject.createDefault(Unit)

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    fun observeStore(): Observable<StoreStatus> = storesManager.observeStoreStatus()

    fun observeProspectuses(): Observable<State<List<UiProspectus>>> = Observables.combineLatest(storesManager.observeStoreStatus(), prospectusesRetry)
            .switchMap { (storeStatus, _) ->
                when (storeStatus) {
                    is StorePresent -> prospectusRepository.getProspectuses(storeStatus.toStoreOrException().id)
                            .subscribeOn(ItmSchedulers.io())
                            .map { list -> list.map { prospectus -> prospectus.toUiProspectus(androidResources) }.toState() }
                            .toObservable()
                            .startWith(loading())
                            .onErrorResumeNext { t: Throwable -> Observable.just(t.toState()) }
                    else -> Observable.just(State.Error(StoreStatusException(storeStatus)))
                }

            }

    fun observePendingOrders(): Maybe<UiPendingOrder> {
        return Single.create<Boolean> { emitter -> emitter.onSuccess(userSession.isSignedIn()) }
                .flatMapMaybe { userIsSignedIn ->
                    when {
                        userIsSignedIn -> orderPlacedRepository.placedOrders(accountId = userProfile.getAuthProfile()!!.accountId,
                                                                             withOnGoing = true,
                                                                             withProductDetails = true,
                                                                             withStoreDetails = true,
                                                                             resultCount = 10)
                                .flatMapMaybe { orderList ->
                                    orderList.nearestPickupTimeOrder()?.let { order ->
                                        Maybe.create<UiPendingOrder> {
                                            it.onSuccess(order.toUiPendingOrder(androidResources))
                                        }
                                    } ?: Maybe.create<UiPendingOrder> { it.onComplete() }
                                }
                        else -> Maybe.create<UiPendingOrder> { it.onComplete() }
                    }
                }
    }

    fun observeShops(): Observable<State<HomeShops>> {
        return shopsRetry.flatMap {
            getHomeShopsUseCase.execute()
                    .mapState()
        }.subscribeOn(ItmSchedulers.io())
    }

    fun observeStoreNextTimeSlot(): Single<NextTimeSlot> {
        return storeNextTimeSlotInteractor.execute()
    }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()

    fun retryProspectusesLoad(): Unit = prospectusesRetry.onNext(Unit)
    fun retryShopsLoad(): Unit = shopsRetry.onNext(Unit)

}