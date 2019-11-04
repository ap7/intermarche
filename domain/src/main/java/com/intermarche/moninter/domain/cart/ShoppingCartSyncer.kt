package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject

interface ShoppingCartSyncer {

    val valorizationNeeded: BehaviorSubject<Boolean>
    val needReLoggingNeed: BehaviorSubject<Boolean>

    /**
     * Start the auto-sync.
     */
    fun initialize()

    /**
     * Stop this component and release all its retained resources.
     */
    fun terminate()

    /**
     * Notify the syncer that it could be interesting to trigger a synchro.
     */
    fun notifyChange()

    /**
     * Process a sync right now, the get the result of the operation.
     */
    fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems>

    fun forceSyncNowBlocking(valorisationNeeded: Boolean): Single<SynchronizedItems>

    /**
     * Request that distant account info should be cleared locally.
     */
    fun clearData(cartType: CartType = ALL): Completable

    fun retryStep1withBlockingCall(): Single<DeliveryMethods>

}
