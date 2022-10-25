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
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartEventType.COMMENT
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY_MKP
import com.intermarche.moninter.domain.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SyncingCartRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isPopupStockPartielEnabled
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.SingleSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

class NetworkShoppingCartSyncer(
    private val cartRepository: SyncingCartRepository,
    private val storeManager: UserStoresManager,
    private val cartApi: CartApi,
    private val networkInfoStream: NetworkInfoStream,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson
) : ShoppingCartSyncer() {
    private var syncInProgressDisposable: Disposable? = null
    private val waitingResults: MutableList<SingleSubject<SynchronizedItems>> = mutableListOf()
    var testing = false

    override val valorizationNeeded: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }
    override val needReLoggingNeed: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }

    override fun initialize() {
        // Schedule an update when network is up again
        compositeDisposable += networkInfoStream.observeNetworkInfo()
            .filter { it.isConnected }
            .subscribe({ notifyChange() }, {
                Timber.e(it)
            })
    }

    override fun notifyChange() {
        runSync().subscribe({}, { Timber.e(it) })
    }

    override fun runSync(): Single<SynchronizedItems> {
        val result = SingleSubject.create<SynchronizedItems>()

        synchronized(this) {
            syncInProgressDisposable?.dispose()

            waitingResults.add(result)
            syncInProgressDisposable = doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, { Timber.e(it) })
        }
        return result
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun doSync(): Completable {
        return try {
            forceSyncNow(valorizationNeeded.value ?: false)
                .doOnSuccess { synchronizedItems ->
                    synchronized(this) {
                        waitingResults.forEach { it.onSuccess(synchronizedItems) }
                        syncInProgressDisposable = null
                    }
                }.doOnError { e ->
                    synchronized(this) {
                        waitingResults.forEach { it.onError(e) }
                        syncInProgressDisposable = null
                    }
                }.ignoreElement().onErrorComplete()
        } catch (e: Exception) {
            Completable.complete()
        }
    }

    override fun clearData(): Completable {
        return cartRepository.drop()
    }

    override fun work() {
        initialize()
    }

    /* *********************************************
     * Core business
     * *********************************************/

    internal fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems> {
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
                clearBasketIfNeeded()
                    .toSingleDefault(it)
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
        return storeManager.getStoreOrError()
            .flatMap {
                cartApi.synchronizeCart(
                    storeId = it.id,
                    actions = getActions(valorisationNeeded),
                    synchronizeCartRequestJson = SynchronizeCartRequestJson(
                        events = events.map { it.toJson(minimumEventDate) },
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

    private fun clearBasketIfNeeded(): Completable {
        val authProfile = onlinePreferences.getAuthProfile()

        return if (cartRepository.popDeleteRemoteCartOnNextSync() && authProfile != null) {
            cartApi.clearSellerCart(authProfile.accountId, null)
                .subscribeOn(ItmSchedulers.io())
        } else Completable.complete()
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
    }
}
