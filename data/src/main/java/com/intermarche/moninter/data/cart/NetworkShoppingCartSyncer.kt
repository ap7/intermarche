package com.intermarche.moninter.data.cart

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.isAccountIncomplete
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.SocialAccountIncompleteException
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SyncingCartRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isPopupStockPartielEnabled
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.SingleSubject
import kotlinx.coroutines.rx2.rxCompletable
import timber.log.Timber

@Deprecated("Delete with FF isAnonymousCartEnabled")
@Suppress("LongParameterList")
class NetworkShoppingCartSyncer(
    private val cartRepository: SyncingCartRepository,
    private val storeManager: UserStoresManager,
    private val cartApi: CartApi,
    private val networkInfoStream: NetworkInfoStream,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson,
    private val trackingContextCollector: PartnerTrackingContextCollector,
) : ShoppingCartSyncer() {
    private var syncInProgressDisposable: Disposable? = null
    private val waitingResults: MutableList<SingleSubject<SynchronizedItems>> = mutableListOf()
    var testing = false

    override val valorizationNeeded: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }
    override val needReLoggingNeed: BehaviorSubject<Boolean> =
        BehaviorSubject.create<Boolean>().apply { onNext(false) }

    val compositeDisposable = CompositeDisposable()

    override fun initialize() {
        if (!FeatureFlippingConfig.isAnonymousCartEnabled()) {
            // Schedule an update when network is up again
            compositeDisposable += networkInfoStream.observeNetworkInfo()
                .filter { it.isConnected }
                .subscribe({ notifyChange() }, {
                    Timber.e(it)
                })
        }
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

    /* *********************************************
     * Core business
     * *********************************************/

    internal fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems> {
        val isUserConnected = onlinePreferences.getAuthProfile() != null
        val isAccountIncomplete = onlinePreferences.getAccount()?.isAccountIncomplete() ?: false
        return if (isAccountIncomplete) {
            Single.error(
                SocialAccountIncompleteException(),
            )
        } else {
            getElementsForSync(
                isAlreadyPersistedCart = (
                    isUserConnected ||
                        (cartRepository.isAnonymousCartEnabled && cartRepository.anonymousCartId != null)
                    ),
            ).flatMap { (cartSnapshot, events) ->
                if (events.isNotEmpty()) {
                    trackingContextCollector.generateTrackingData(originType = OriginType.AddToBasket)
                }
                synchronizeAndWriteRepository(
                    cartSnapshot,
                    events,
                    valorisationNeeded,
                    isUserConnected,
                )
                    .map {
                        if (events.isNotEmpty()) {
                            trackingContextCollector.recycle()
                        }
                        it.toSynchronizedItems()
                    }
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
                                isPersistedCart = (
                                    isUserConnected || cartRepository.isAnonymousCartEnabled
                                    ),
                                cartId = it.cartId,
                            )
                        } else {
                            Single.just(it)
                        }
                    }
            }
        }
    }

    private fun getElementsForSync(isAlreadyPersistedCart: Boolean): Single<ElementsForSync> {
        return cartRepository.getElementsForSync(isAlreadyPersistedCart)
            .flatMap {
                clearBasketIfNeeded()
                    .toSingleDefault(it)
            }
    }

    private fun synchronizeAndWriteRepository(
        cartSnapshot: CartSnapshot?,
        events: List<CartEvent>,
        valorisationNeeded: Boolean,
        isUserConnected: Boolean,
    ): Single<ShoppingCartJson> {
        val minimumEventDate = cartSnapshot?.lastSyncDate?.plusSeconds(1)
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        val anonymousCartId = cartRepository.anonymousCartId?.takeIf {
            rcId == null && cartRepository.isAnonymousCartEnabled
        }
        return storeManager.getStoreOrError()
            .flatMap {
                cartApi.synchronizeCart(
                    storeId = it.id,
                    actions = getActions(valorisationNeeded),
                    synchronizeCartRequestJson = SynchronizeCartRequestJson(
                        events = events.map { it.toJson(minimumEventDate) },
                        lastSynchronizedCart = cartSnapshot?.toJson(
                            it.id,
                            gson,
                        ),
                    ),
                    rcId = rcId,
                    isActiveAnonymousPersistence = if (
                        cartRepository.isAnonymousCartEnabled && !isUserConnected
                    ) {
                        true
                    } else {
                        null
                    },
                    anonymousCartId = anonymousCartId,

                )
            }.subscribeOn(ItmSchedulers.io())
    }

    private fun getActions(valorisationNeeded: Boolean): List<String> =
        if (!valorisationNeeded) emptyList() else listOf("VALUATION", "ANIMATIONS")

    private fun clearBasketIfNeeded(): Completable {
        val authProfile = onlinePreferences.getAuthProfile()

        return if (cartRepository.popDeleteRemoteCartOnNextSync() && authProfile != null) {
            rxCompletable {
                cartApi.deleteCarts(authProfile.accountId, null)
            }.subscribeOn(ItmSchedulers.io())
        } else {
            Completable.complete()
        }
    }
}
