package com.intermarche.moninter.data.cart

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.newcart.EventJson
import com.intermarche.moninter.data.network.cart.newcart.EventJson.CartSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.newcart.EventJson.ProductCommentEventJson
import com.intermarche.moninter.data.network.cart.newcart.EventJson.ProductSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.newcart.EventJson.QuantityEventJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson
import com.intermarche.moninter.data.network.checkout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartEventType.CLEAR
import com.intermarche.moninter.domain.cart.CartEventType.COMMENT
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
import com.intermarche.moninter.domain.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SyncingCartRepository
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isPopupStockPartielEnabled
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class NetworkShoppingCartSyncer(
    private val cartRepository: SyncingCartRepository,
    private val storeManager: UserStoresManager,
    private val cartApi: CartApi,
    private val networkInfoStream: NetworkInfoStream,
    private val onlinePreferences: OnlinePreferences,
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val gson: Gson
) : ShoppingCartSyncer() {

    private val needsUpdate = PublishSubject.create<Unit>()
    private var needRsync = false

    private var syncInProgress = false
    var testing = false

    override val valorizationNeeded: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }
    override val needReLoggingNeed: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }

    override fun initialize() {
        compositeDisposable.clear()
        compositeDisposable += needsUpdate
            .switchMapSingle { processSync() }
            .subscribeOn(ItmSchedulers.computation())
            .observeOn(ItmSchedulers.computation())
            .subscribe({
                checkForRsync()
            }, {
                Timber.e(it)
                checkForRsync()
            })

        // Schedule an update when network is up again
        compositeDisposable += networkInfoStream.observeNetworkInfo()
            .filter { it.isConnected }
            .subscribe({ needsUpdate.onNext(Unit) }, {
                Timber.e(it)
            })
    }

    private fun checkForRsync() {
        syncInProgress = false
        if (needRsync) {
            notifyChange()
            needRsync = false
        }
    }

    override fun notifyChange() {
        if (!syncInProgress) {
            syncInProgress = true
            needsUpdate.onNext(Unit)
        } else {
            needRsync = true
        }
    }

    override fun clearData(): Completable {
        return cartRepository.drop()
    }

    override fun retryStepOneWithBlockingCall(): Observable<Deliveries> {
        val customerId = onlinePreferences.getAuthProfile()?.accountId
        return if (customerId.isNullOrBlank()) {
            Observable.error(Throwable("no account found"))
        } else forceSyncBlocking()
            .flatMap {
                storeManager.getStoreOrError()
                    .flatMap { store ->
                        checkoutTunnelApi.getDeliveries(
                            customerId = customerId,
                            request = CheckoutRequestJson.buildCheckoutRequestV2Json(
                                it,
                                storeId = store.id
                            )
                        )
                    }
            }.map {
                it.toSynchronizedItems()
            }
            .flatMapObservable {
                Observable.just(
                    Deliveries(
                        itmDeliveryMethods = it.getTimeSlots(),
                        mkpDeliveryMethods = it.getMkpPackages(),
                        defaultPaymentTypes = it.defaultPayments
                    )
                )
            }
            .doOnError { error ->
                if (error is ShoppingCartConflictFoundException) {
                    error.synchronizedItems.let {
                        cartRepository.setSnapshotAfterSync(emptyList(), it, true)
                    }
                }
            }
    }

    override fun work() {
        initialize()
    }

    /* *********************************************
     * Core business
     * *********************************************/

    // Use a Single<Unit> because RX does not support switchMapCompletable()
    private fun processSync(): Single<Unit> = forceSyncNow(valorizationNeeded.value ?: false)
        .map { Unit }
        .onErrorReturn {
            Unit
        }

    override fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems> {
        val isUserConnected = onlinePreferences.getAuthProfile() != null

        return getElementsForSync(isUserConnected)
            .flatMap { (cartSnapshot, events) ->
                synchronizeAndWriteRepository(
                    cartSnapshot,
                    events,
                    valorisationNeeded,
                    isUserConnected
                )
                    .map { it.toSynchronizedItems() }
                    .map {
                        if (isPopupStockPartielEnabled()) {
                            it.conflict?.stockChanged?.let { ids ->
                                onlinePreferences.saveStockChanged(ids)
                            }
                        }
                        it
                    }
                    .flatMap {
                        if (!testing) {
                            cartRepository.setSnapshotAfterSyncBlock(
                                validatedItems = events,
                                synchronizedItems = it,
                                isUserConnected = isUserConnected,
                                cartId = it.cartId
                            )
                        } else {
                            Single.just(it)
                        }
                    }
            }
    }

    private fun getElementsForSync(isUserConnected: Boolean): Single<ElementsForSync> {
        return cartRepository.getElementsForSync(isUserConnected)
            .flatMap {
                clearBasketIfNeeded(it)
                    .toSingleDefault(it)
            }
    }

    override fun forceSyncNowBlocking(valorisationNeeded: Boolean): Single<SynchronizedItems> {
        val isUserConnected = onlinePreferences.getAuthProfile() != null
        return getElementsForSync(isUserConnected)
            .flatMap { (cartSnapshot, events) ->
                synchronizeAndWriteRepository(
                    cartSnapshot = cartSnapshot,
                    events = events,
                    valorisationNeeded = valorisationNeeded,
                    isUserConnected = isUserConnected
                )
                    .map { it.toSynchronizedItems() }
                    .flatMap {
                        cartRepository.setSnapshotAfterSyncBlock(
                            validatedItems = events,
                            synchronizedItems = it,
                            isUserConnected = isUserConnected,
                            cartId = it.cartId
                        )
                    }
            }
    }

    private fun forceSyncBlocking(): Single<ShoppingCartJson> {
        val isUserConnected = onlinePreferences.getAuthProfile() != null
        return cartRepository.getElementsForSync(isUserConnected)
            .flatMap {
                clearBasketIfNeeded(it)
                    .toSingleDefault(it)
            }
            .flatMap { (cartSnapshot, events) ->
                synchronizeAndWriteRepository(cartSnapshot, events, false, isUserConnected)
                    .flatMap { shoppingCartJson ->
                        cartRepository.setSnapshotAfterSyncBlock(
                            validatedItems = events,
                            synchronizedItems = shoppingCartJson.toSynchronizedItems(),
                            isUserConnected = isUserConnected,
                            cartId = shoppingCartJson.globalCartId
                        ).map {
                            shoppingCartJson
                        }
                    }
            }
    }

    private fun synchronizeAndWriteRepository(
        cartSnapshot: CartSnapshot?,
        events: List<CartEvent>,
        valorisationNeeded: Boolean,
        isUserConnected: Boolean
    ): Single<ShoppingCartJson> {
        val minimumEventDate = cartSnapshot?.lastSyncDate?.plusSeconds(1)
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        val keptEvents = (
            events.filter { it.type != CLEAR }
            ).map { it.toJson(minimumEventDate) }
        return storeManager.getStoreOrError()
            .flatMap {
                cartApi.synchronizeCart(
                    storeId = it.id,
                    actions = getActions(valorisationNeeded),
                    synchronizeCartRequestJson = SynchronizeCartRequestJson(
                        events = keptEvents,
                        lastSynchronizedCart = if (!isUserConnected) null else cartSnapshot?.toJson(
                            it.id,
                            gson
                        )
                    ),
                    rcId = rcId
                )
            }.subscribeOn(ItmSchedulers.io())
    }

    private fun getActions(valorisationNeeded: Boolean): List<String> =
        if (!valorisationNeeded) emptyList() else listOf("VALUATION", "ANIMATIONS")

    private fun clearBasketIfNeeded(elementsForSync: ElementsForSync): Completable {
        val authProfile = onlinePreferences.getAuthProfile()

        return when {
            // If no event is a clear, then nothing special to do, process to a normal sync
            elementsForSync.events.none { it.type == CLEAR } -> Completable.complete()

            // User is not logged => process clear locally
            authProfile == null -> Completable.complete()

            // User is logged AND a clear event is in the pipe => process an API call to "clearItm shopping cart"
            else -> {
                val cartSellers =
                    elementsForSync.events.filter { it.type == CLEAR }.mapNotNull { it.sellerId }
                        .toList()
                Completable.concatArray(
                    *cartSellers.map {
                        cartApi.clearSellerCart(authProfile.accountId, it)
                            .subscribeOn(ItmSchedulers.io())
                    }.toTypedArray()
                )
            }
        }
    }
}

private fun CartEvent.toJson(minimumEventDate: ZonedDateTime?): EventJson {
    val eventDate = when {
        minimumEventDate == null -> date
        minimumEventDate > date -> minimumEventDate
        else -> date
    }

    return when (type) {
        QUANTITY -> QuantityEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            quantityDiff = quantityDiff,
            lastQuantity = lastQuantity
        )

        SUBSTITUTION -> ProductSubstitutionEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            acceptsSubstitution = acceptsSubstitution,
            modificationDate = eventDate
        )

        COMMENT -> ProductCommentEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            comment = this.comment
        )

        // Should not happen we do not have this events with V2
        QUANTITY_MKP -> throw IllegalStateException(
            "QUANTITY_MKP events should not exist with cart V2 !"
        )

        CART_SUBSTITUTION -> CartSubstitutionEventJson(
            catalog = catalog,
            modificationDate = eventDate,
            acceptsSubstitution = acceptsSubstitution
        )

        CLEAR -> throw IllegalStateException(
            "CLEAR events should not be sent as events inside sync !"
        )
    }
}
