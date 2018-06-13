package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.StoreUpdated
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Completable
import io.reactivex.Single


/**
 * Save the user's drive store. Depending on whether the user is authenticated or not, this will also trigger a sync.
 */
class SaveUserDriveStoreInteractor(private val userProfile: UserProfile, private val accountService: AccountService, private val appLifecycleSyncer: AppLifecycleSyncer) {

    fun execute(driveStore: Store): Completable {

        if (driveStore.isPrivate && !userProfile.hasAccessToStore(driveStore.id)) {
            return Completable.error(PrivateStoreException())
        }

        val doLocalSaveCompletable = Completable.fromAction { userProfile.saveDriveStore(driveStore) }
        val authProfile = userProfile.getAuthProfile()

        return if (authProfile == null) {
            doLocalSaveCompletable
        } else {
            remoteUpdateAccount(authProfile, driveStore)
                    .andThen(doLocalSaveCompletable)
        }.doOnComplete { appLifecycleSyncer.processLifecycleEvent(StoreUpdated()) }
    }

    private fun remoteUpdateAccount(authProfile: AuthProfile, driveStore: Store): Completable =
            accountService.updateAccount(
                    authProfile.accountId,
                    AccountRequestBuilder.createAccount {
                        storeId = driveStore.id
                    }
            )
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
class StoreNextTimeSlotInteractor(private val userProfile: UserProfile, private val storeRepository: StoreRepository) {

    fun execute(): Single<NextTimeSlot> {
        return userProfile.getDriveStore()?.let { storeRepository.getNextTimeSlot(it.id) } ?: Single.error(IllegalStateException("Store should be set at this point"))
    }

}

class PrivateStoreException : Exception("This store is private and requires an access code")