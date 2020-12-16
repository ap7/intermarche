package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.StartAppWorker
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject

abstract class ShoppingCartSyncer : StartAppWorker() {

    abstract val valorizationNeeded: BehaviorSubject<Boolean>
    abstract val needReLoggingNeed: BehaviorSubject<Boolean>

    /**
     * Start the auto-sync.
     */
    abstract fun initialize()


    /**
     * Notify the syncer that it could be interesting to trigger a synchro.
     */
    abstract fun notifyChange()

    /**
     * Process a sync right now, the get the result of the operation.
     */
    abstract fun forceSyncNow(valorisationNeeded: Boolean): Single<SynchronizedItems>

    abstract fun forceSyncNowBlocking(valorisationNeeded: Boolean): Single<SynchronizedItems>

    /**
     * Request that distant account info should be cleared locally.
     */
    abstract fun clearData(cartType: CartType = ALL): Completable

    abstract fun retryStep1withBlockingCall(): Observable<Deliveries>

    abstract fun retryStepOneWithBlockingCallV2(): Observable<Deliveries>

}
