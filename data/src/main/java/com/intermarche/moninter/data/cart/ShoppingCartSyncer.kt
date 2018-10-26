package com.intermarche.moninter.data.cart

import com.intermarche.moninter.data.cart.CartEventType.CLEAR
import com.intermarche.moninter.data.cart.CartEventType.QUANTITY
import com.intermarche.moninter.data.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequestJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.ZonedDateTime
import java.util.concurrent.TimeUnit.MILLISECONDS

class ShoppingCartSyncer(private val cartRepository: LocalShoppingCartRepository,
                         private val shoppingCartApi: ShoppingCartApi,
                         private val networkInfoStream: NetworkInfoStream,
                         private val onlinePreferences: OnlinePreferences,
                         private val debounceTimeMillis: Long = 1000) {

    private val compositeDisposable = CompositeDisposable()
    private val needsUpdate = PublishSubject.create<Unit>()

    fun initialize() {
        compositeDisposable.clear()

        // Synchronize data upon 'notifyChange' events
        // Debounce every 700ms
        // Cancel ongoing syncs when too long and a new one was sent later
        compositeDisposable += needsUpdate
                .debounce(debounceTimeMillis, MILLISECONDS)
                .switchMapSingle { _ -> processSync() }
                .subscribeOn(ItmSchedulers.computation())
                .observeOn(ItmSchedulers.computation())
                .subscribe()

        // Schedule an update when network is up again
        compositeDisposable += networkInfoStream.observeNetworkInfo()
                .filter { it.isConnected }
                .subscribe { needsUpdate.onNext(Unit) }
    }

    fun terminate() {
        compositeDisposable.clear()
    }

    fun notifyChange() {
        needsUpdate.onNext(Unit)
    }

    /* *********************************************
     * Core business
     * *********************************************/

    // Use a Single<Unit> because RX does not support switchMapCompletable()
    private fun processSync(): Single<Unit> = forceSyncNow(false)
            .map { Unit }
            .onErrorReturn { Unit }


    fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems> {
        return cartRepository.getElementsForSync()
                .flatMap {
                    clearBasketIfNeeded(it)
                            .toSingleDefault(it)
                }
                .flatMap { (cartSnapshot, events, isSubstitutable) ->
                    synchronizeAndWriteRepository(cartSnapshot, events, valorisationNeeded, isSubstitutable)
                            .doOnSuccess {
                                cartRepository.setSnapshotAfterSync(
                                        validatedItems = events,
                                        synchronizedItems = it.toSynchronizedItems())
                            }
                }
                .map { it.toSynchronizedItems() }
    }

    private fun synchronizeAndWriteRepository(cartSnapshot: CartSnapshot?, events: List<CartEvent>, valorisationNeeded: Boolean, isSubstitutable: Boolean): Single<ShoppingCartJson> {
        val minimumEventDate = cartSnapshot?.lastSyncDate?.plusSeconds(1)

        val keptEvents = events.takeLastWhile { it.type != CLEAR }.map { it.toJson(minimumEventDate) } // Keep only events that are posterior to CLEAR event
        val shoppingCart = if (events.any { it.type == CLEAR }) null else cartSnapshot?.toJson() // If CLEAR event happened, snapshot should not be sent (it should be empty now)

        return shoppingCartApi.synchronize(
                ShoppingCartSynchronizeRequestJson(
                        shoppingCart = shoppingCart,
                        events = keptEvents,
                        valorize = valorisationNeeded,
                        isSubstitutable = isSubstitutable
                ))
                .subscribeOn(ItmSchedulers.io())
    }

    private fun clearBasketIfNeeded(elementsForSync: ElementsForSync): Completable {
        if (elementsForSync.events.none { it.type == CLEAR }) {
            // If no element is a clear, then nothing special to do, process to a normal sync
            return Completable.complete()
        } else {
            val accountId = onlinePreferences.getAuthProfile()?.accountId
                    ?: return Completable.error(IllegalStateException("An auth state should exist at this point !"))

            // If there is a clear, only keep latest elements
            return shoppingCartApi.clear(accountId)
                    .subscribeOn(ItmSchedulers.io())
        }
    }

}

private fun CartSnapshot.toJson() = LastSynchronizedShoppingCartJson(
        lastSynchronizedDate = this.lastSyncDate,
        products = this.syncedItems.map { it.toJson() }
)

private fun SnapshotItem.toJson() = ItemJson(ProductJson(productId, privateData), quantity, acceptSubstitution)

private fun CartEvent.toJson(minimumEventDate: ZonedDateTime?): EventJson {

    val eventDate = when {
        minimumEventDate == null -> date
        minimumEventDate > date -> minimumEventDate
        else -> date
    }

    return when (type) {
        QUANTITY -> EventJson(
                productId = this.productId,
                acceptsSubstitution = null, // FIXME with API v3 -> this.acceptsSubstitution + event type,
                modificationDate = eventDate,
                privateData = this.productPrivateData,
                quantityDiff = this.quantityDiff
        )
        SUBSTITUTION -> EventJson(
                productId = this.productId,
                acceptsSubstitution = acceptsSubstitution,
                quantityDiff = null,
                privateData = this.productPrivateData,
                modificationDate = eventDate
        )
        CLEAR -> throw IllegalStateException("CLEAR events should not be sent as events inside sync !")
    }
}