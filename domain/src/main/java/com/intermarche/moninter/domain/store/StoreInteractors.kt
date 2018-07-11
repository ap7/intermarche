package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.StoreUpdated
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Single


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

    fun execute(): Single<NextTimeSlot> {
        return storesManager.getStoreOrError()
                .flatMap { storeRepository.getNextTimeSlot(it.id) }
    }

}

class PrivateStoreException : Exception("This store is private and requires an access code")