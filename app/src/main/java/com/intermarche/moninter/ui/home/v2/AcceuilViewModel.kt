package com.intermarche.moninter.ui.home.v2

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.INELIGIBLE
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NOT_CONNECTED
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.NO_LOYALTY
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.nearestPickupTimeOrder
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.replayWhen
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.loyalty.LoyaltyDownloadableVouchersViewModel
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsListener
import com.intermarche.moninter.ui.home.view.HomeShopAnimationsViewModel
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.toState
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime

class AcceuilViewModel(private val shoppingCart: ShoppingCart,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       private val prospectusRepository: ProspectusRepository,
                       private val shopAnimationsRepository: ShopAnimationsRepository,
                       private val orderPlacedRepository: OrdersPlacedRepository,
                       private val loyaltyRepository: LoyaltyRepository,
                       private val storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                       private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
                       private val getUserVoucherInteractor: GetUserVouchersInteractor,
                       private val userSession: UserSession,
                       private val syncAccountInteractor: SyncAccountInteractor,
                       private val androidResources: AndroidResources,
                       private val userLocalStoreRepository: UserLocalStoreRepository) {


    private val nextSlotsRetry = PublishSubject.create<Unit>()

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    fun observeStore(): Observable<StoreStatus> = storesManager.observeStoreStatus()

    fun observeStoreNextTimeSlot(): Observable<Optional<NextTimeSlot>> {
        return storeNextTimeSlotInteractor.execute(nextSlotsRetry)
    }

    fun requestAccountSync(): Completable = syncAccountInteractor.doSync()
}