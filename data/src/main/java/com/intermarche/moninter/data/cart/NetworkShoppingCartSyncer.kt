package com.intermarche.moninter.data.cart

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.EventJson.CartSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.MkpQuantityEventJson
import com.intermarche.moninter.data.network.cart.EventJson.ProductCommentEventJson
import com.intermarche.moninter.data.network.cart.EventJson.ProductSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.QuantityEventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequestJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.newcart.CartApi
import com.intermarche.moninter.data.network.cart.newcart.EventJsonV2
import com.intermarche.moninter.data.network.cart.newcart.EventJsonV2.CartSubstitutionEventJsonV2
import com.intermarche.moninter.data.network.cart.newcart.EventJsonV2.ProductCommentEventJsonV2
import com.intermarche.moninter.data.network.cart.newcart.EventJsonV2.ProductSubstitutionEventJsonV2
import com.intermarche.moninter.data.network.cart.newcart.EventJsonV2.QuantityEventJsonV2
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.toSynchronizedItems
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.checkout.newcheckout.toJson
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.ValidationShoppingCartConflictFoundException
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartEventType.CLEAR
import com.intermarche.moninter.domain.cart.CartEventType.COMMENT
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
import com.intermarche.moninter.domain.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SyncingCartRepository
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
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
    private val shoppingCartApi: ShoppingCartApi,
    private val cartApi: CartApi,
    private val networkInfoStream: NetworkInfoStream,
    private val onlinePreferences: OnlinePreferences,
    private val checkoutApi: CheckoutApi,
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

    override fun clearData(cartType: CartType): Completable {
        return cartRepository.drop(cartType)
    }

    override fun retryStep1withBlockingCall(): Observable<Deliveries> {
        return forceSyncBlocking()
            .flatMap {
                storeManager.getStoreOrError()
                    .flatMap { store ->
                        checkoutApi.getDeliveryMethods(
                            CheckoutRequestJson(
                                shoppingCart = CheckoutRequestJson.buildShoppingCartJson(
                                    it
                                ),
                                storeId = store.id
                            )
                        )
                    }
            }.map {
                it.toCheckoutMethods()
            }
            .flatMapObservable { Observable.just(Deliveries(itmDeliveryMethods = it)) }
            .doOnError { t ->
                if (t is ValidationShoppingCartConflictFoundException) {
                    t.deliveryMethods?.shoppingCart?.let {
                        cartRepository.setSnapshotAfterSync(emptyList(), it, true)
                    }
                }
            }
    }

    override fun retryStepOneWithBlockingCallV2(): Observable<Deliveries> {
        val customerId = onlinePreferences.getAuthProfile()?.accountId
        return if (customerId.isNullOrBlank()) {
            Observable.error(Throwable("no account found"))
        } else forceSyncBlockingV2()
            .flatMap {
                storeManager.getStoreOrError()
                    .flatMap { store ->
                        checkoutTunnelApi.getDeliveries(
                            customerId = customerId,
                            request = CheckoutRequestV2Json.buildCheckoutRequestV2Json(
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
                if (FeatureFlippingConfig.isMkpV2Enabled()) {
                    synchronizeAndWriteRepositoryV2(
                        cartSnapshot,
                        events,
                        valorisationNeeded,
                        isUserConnected
                    )
                        .map { it.toSynchronizedItems() }
                } else {
                    synchronizeAndWriteRepository(
                        cartSnapshot,
                        events,
                        valorisationNeeded,
                        isUserConnected
                    )
                        .map { it.toSynchronizedItems() }
                }
                    .map {
                        it.conflict?.stockChanged?.let { ids ->
                            onlinePreferences.saveStockChanged(ids)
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
                if (FeatureFlippingConfig.isMkpV2Enabled()) {
                    synchronizeAndWriteRepositoryV2(
                        cartSnapshot = cartSnapshot,
                        events = events,
                        valorisationNeeded = valorisationNeeded,
                        isUserConnected = isUserConnected
                    )
                        .map { it.toSynchronizedItems() }
                } else {
                    synchronizeAndWriteRepository(
                        cartSnapshot,
                        events,
                        valorisationNeeded,
                        isUserConnected
                    )
                        .map { it.toSynchronizedItems() }
                }
                    .map {
                        cartRepository.setSnapshotAfterSyncBlock(
                            validatedItems = events,
                            synchronizedItems = it,
                            isUserConnected = isUserConnected,
                            cartId = it.cartId
                        )
                        it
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
                    .map {
                        cartRepository.setSnapshotAfterSyncBlock(
                            validatedItems = events,
                            synchronizedItems = it.toSynchronizedItems(),
                            isUserConnected = isUserConnected,
                            cartId = it.cartId
                        )
                        it
                    }
            }
    }

    private fun forceSyncBlockingV2(): Single<ShoppingCartJsonV2> {
        val isUserConnected = onlinePreferences.getAuthProfile() != null
        return cartRepository.getElementsForSync(isUserConnected)
            .flatMap {
                clearBasketIfNeeded(it)
                    .toSingleDefault(it)
            }
            .flatMap { (cartSnapshot, events) ->
                synchronizeAndWriteRepositoryV2(cartSnapshot, events, false, isUserConnected)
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

        val keptEvents = (
            if (isUserConnected) events.takeLastWhile { it.type != CLEAR }
            else events.filter { it.type != CLEAR } // Keep only events that are posterior to CLEAR event
            ).map { it.toJson(minimumEventDate) }
        val shoppingCart =
            if (events.any { it.type == CLEAR } || !isUserConnected) null else cartSnapshot?.toJson() // If CLEAR event happened, snapshot should not be sent (it should be empty now)

        return storeManager.getStoreOrError()
            .flatMap {
                shoppingCartApi.synchronize(
                    storeId = it.id,
                    actions = getActions(valorisationNeeded),
                    shoppingCart = ShoppingCartSynchronizeRequestJson(
                        shoppingCart = shoppingCart,
                        events = keptEvents
                    )
                )
            }.subscribeOn(ItmSchedulers.io())
    }

    private fun synchronizeAndWriteRepositoryV2(
        cartSnapshot: CartSnapshot?,
        events: List<CartEvent>,
        valorisationNeeded: Boolean,
        isUserConnected: Boolean
    ): Single<ShoppingCartJsonV2> {
        val minimumEventDate = cartSnapshot?.lastSyncDate?.plusSeconds(1)
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        val keptEvents = (
            events.filter { it.type != CLEAR }
            ).map { it.toJsonV2(minimumEventDate) }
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
        if (!valorisationNeeded) emptyList() else if (FeatureFlippingConfig.isMkpV2Enabled()) listOf(
            "VALUATION",
            "ANIMATIONS"
        ) else listOf("VALORISATION", "ANIMATIONS")

    private fun clearBasketIfNeeded(elementsForSync: ElementsForSync): Completable {
        val authProfile = onlinePreferences.getAuthProfile()

        return when {
            // If no event is a clear, then nothing special to do, process to a normal sync
            elementsForSync.events.none { it.type == CLEAR } -> Completable.complete()

            // User is not logged => process clear locally
            authProfile == null -> Completable.complete()

            // User is logged AND a clear event is in the pipe => process an API call to "clearItm shopping cart"
            else -> if (FeatureFlippingConfig.isMkpV2Enabled()) {
                val cartSellers =
                    elementsForSync.events.filter { it.type == CLEAR }.mapNotNull { it.sellerId }
                        .toList()
                Completable.concatArray(
                    *cartSellers.map {
                        cartApi.clearSellerCart(authProfile.accountId, it)
                            .subscribeOn(ItmSchedulers.io())
                    }.toTypedArray()
                )
            } else {
                shoppingCartApi
                    .clear(authProfile.accountId)
                    .subscribeOn(ItmSchedulers.io())
            }
        }
    }
}

private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(
    lastSynchronizedDate = this.lastSyncDate,
    products = this.syncedItems.map { it.toJson() }
)

private fun SnapshotItem.toJson() = ItemJson(
    ProductJson(
        productId, privateData = privateData,
        offers = offers
            ?: emptyList()
    ),
    quantity, comment, acceptsSubstitution = acceptSubstitution
)

private fun CartEvent.toJson(minimumEventDate: ZonedDateTime?): EventJson {

    val eventDate = when {
        minimumEventDate == null -> date
        minimumEventDate > date -> minimumEventDate
        else -> date
    }

    return when (type) {
        QUANTITY -> QuantityEventJson(
            productId = this.productId,
            modificationDate = eventDate,
            privateData = this.productPrivateData,
            quantityDiff = this.quantityDiff
        )
        SUBSTITUTION -> ProductSubstitutionEventJson(
            productId = this.productId,
            acceptsSubstitution = acceptsSubstitution,
            privateData = this.productPrivateData,
            modificationDate = eventDate
        )
        CART_SUBSTITUTION -> CartSubstitutionEventJson(
            modificationDate = eventDate,
            acceptsSubstitution = acceptsSubstitution
        )
        COMMENT -> ProductCommentEventJson(
            productId = this.productId,
            privateData = this.productPrivateData,
            modificationDate = eventDate,
            comment = this.comment
        )
        QUANTITY_MKP -> MkpQuantityEventJson(
            offerId = this.offerId,
            modificationDate = eventDate,
            quantityCount = quantityCount ?: 0,
            quantityIncrementation = quantityDiff,
            productId = productId
        )

        CLEAR -> throw IllegalStateException("CLEAR events should not be sent as events inside sync !")
    }
}

private fun CartEvent.toJsonV2(minimumEventDate: ZonedDateTime?): EventJsonV2 {
    val eventDate = when {
        minimumEventDate == null -> date
        minimumEventDate > date -> minimumEventDate
        else -> date
    }

    return when (type) {
        QUANTITY -> QuantityEventJsonV2(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            quantityDiff = quantityDiff,
            lastQuantity = lastQuantity
        )

        SUBSTITUTION -> ProductSubstitutionEventJsonV2(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            acceptsSubstitution = acceptsSubstitution,
            modificationDate = eventDate
        )

        COMMENT -> ProductCommentEventJsonV2(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            comment = this.comment
        )

        // Should not happen we do not have this events with V2
        QUANTITY_MKP -> throw IllegalStateException("QUANTITY_MKP events should not exist with cart V2 !")

        CART_SUBSTITUTION -> CartSubstitutionEventJsonV2(
            catalog = catalog,
            modificationDate = eventDate,
            acceptsSubstitution = acceptsSubstitution
        )

        CLEAR -> throw IllegalStateException("CLEAR events should not be sent as events inside sync !")
    }
}
