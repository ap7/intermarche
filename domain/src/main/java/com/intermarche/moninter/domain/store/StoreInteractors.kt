package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.StoreUpdated
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.replayWhen
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber


/**
 * Save the user's drive store. Depending on whether the user is authenticated or not, this will also trigger a sync.
 */
class SaveUserDriveStoreInteractor(private val userProfile: UserProfile, private val storesManager: UserStoresManager, private val appLifecycleSyncer: AppLifecycleSyncer) {

    fun execute(driveStore: Store): Completable {

        if (driveStore.isPrivate && !userProfile.hasAccessToStore(driveStore.id)) {
            return Completable.error(PrivateStoreException())
        }

        return storesManager.saveStore(driveStore).doOnComplete { appLifecycleSyncer.processLifecycleEvent(StoreUpdated()) }
    }
}

/**
 * Save the user's loyalty store.
 */
class SaveUserLoyaltyStoreInteractor(private val userProfile: UserProfile) {

    fun execute(loyaltyStore: Store): Completable {
        return Completable.fromAction { userProfile.saveLoyaltyStore(loyaltyStore) }
    }

}

/**
 * Get store's next time slot
 */
class StoreNextTimeSlotInteractor(private val storeRepository: StoreRepository, private val storesManager: UserStoresManager) {

    fun execute(retryEvent: Observable<Unit> = Observable.empty()): Observable<Optional<NextTimeSlot>> {
        return storesManager.observeStoreStatus()
                .replayWhen(retryEvent)
                .flatMapSingle { (status, force) ->
                    when (status) {
                        is StorePresent -> storeRepository.getNextTimeSlot(status.store.id, force)
                                .subscribeOn(ItmSchedulers.io())
                                .map { some(it) }
                                .doOnError(Timber::e)
                                .onErrorReturn { empty() }
                        else -> Single.just(empty())
                    }
                }
    }

}

class PrivateStoreException : Exception("This store is private and requires an access code")