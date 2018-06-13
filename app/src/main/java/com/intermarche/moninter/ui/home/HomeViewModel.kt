package com.intermarche.moninter.ui.home

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.nearestPickupTimeOrder
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetHomeShopsUseCase
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.signup.StoreNotSelectedException
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val userProfile: UserProfile,
                    private val prospectusRepository: ProspectusRepository,
                    private val orderPlacedRepository: OrdersPlacedRepository,
                    private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                    private val getHomeShopsUseCase: GetHomeShopsUseCase,
                    private val userSession: UserSession,
                    private val syncAccountInteractor: SyncAccountInteractor,
                    private val androidResources: AndroidResources) {

    private val prospectusesRetry = PublishRelay.create<Unit>()
    private val shopsRetry = PublishRelay.create<Unit>()

    fun observeShoppingCart() = observeShoppingCartForToolbar(userProfile, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(userProfile)

    fun observeStore(): Single<Store> {
        return userProfile.observeStore().flatMap {
            if (it.isPresent) Observable.just(it.get()) else Observable.error(StoreNotSelectedException())
        }.firstOrError()
    }

    fun observeProspectuses(): Observable<State<List<UiProspectus>>> = observeStore().toObservable()
            .flatMap { store ->
                prospectusRepository.getProspectuses(store.id)
                        .toObservable()
                        .subscribeOn(ItmSchedulers.io())
                        .map { list -> list.map { prospectus -> prospectus.toUiProspectus(androidResources) } }
            }
            .mapStateWithRetry(prospectusesRetry)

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
        return getHomeShopsUseCase.execute()
                .toObservable()
                .subscribeOn(ItmSchedulers.io())
                .mapStateWithRetry(shopsRetry)
    }

    fun observeStoreNextTimeSlot(): Single<NextTimeSlot> {
        return storeNextTimeSlotInteractor.execute()
    }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()

    fun retryProspectusesLoad(): Unit = prospectusesRetry.accept(Unit)
    fun retryShopsLoad(): Unit = shopsRetry.accept(Unit)

}