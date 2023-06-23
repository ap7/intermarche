package com.intermarche.moninter.domain.store

import androidx.annotation.Keep
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.rx2.rxSingle

/**
 * Save the user's drive store. Depending on whether the user is authenticated or not, this will also trigger a sync.
 */
class SaveUserDriveStoreInteractor(
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val storeRepository: StoreRepository,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository
) {

    fun execute(
        driveStore: Store,
        onComplete: (() -> Unit)? = null,
        ignorePrivatePdv: Boolean = false
    ): Completable {
        if (driveStore.isPrivate && !userProfile.hasAccessToStore(driveStore.id) &&
            !ignorePrivatePdv
        ) {
            return Completable.error(PrivateStoreException(driveStore))
        }

        return storesManager.saveStore(driveStore).doOnComplete {
            onComplete?.invoke()
            cartsSyncerJobsRepository.notifyChange()
        }
    }

    fun saveStoreLocally(store: Store): Completable {
        if (store.isPrivate && !userProfile.hasAccessToStore(store.id)) {
            return Completable.error(PrivateStoreException(store))
        }

        return storesManager.saveStoreToLocalStorage(store).doOnComplete {
            cartsSyncerJobsRepository.notifyChange()
        }
    }

    fun execute(storeId: String): Completable =
        rxSingle { storeRepository.getStoreDetails(storeId).getOrThrow() }
            .flatMapCompletable { execute(it) }
}

/**
 * Save the user's loyalty store.
 */
class SaveUserLoyaltyStoreInteractor(
    private val userProfile: UserProfile,
    private val storeRepository: StoreRepository
) {

    fun execute(loyaltyStore: Store): Completable {
        return Completable.fromAction { userProfile.saveLoyaltyStore(loyaltyStore) }
    }

    fun execute(loyaltyStoreId: String): Completable {
        return rxSingle { storeRepository.getStoreDetails(loyaltyStoreId).getOrThrow() }
            .doOnSuccess { loyaltyStore -> userProfile.saveLoyaltyStore(loyaltyStore) }
            .toCompletable()
    }
}

/**
 * Get store's next time slot
 */
@Suppress("TooGenericExceptionCaught", "SwallowedException")
class StoreNextTimeSlotInteractor(
    private val storeRepository: StoreRepository
) {
    suspend fun getNextTimeSlots(storeId: String?): List<NextTimeSlot> {
        return storeId?.let { id ->
            storeRepository.getNextTimeSlot(id).getOrDefault(emptyList())
        } ?: kotlin.run {
            emptyList()
        }
    }
}

@Keep
class PrivateStoreException(val store: Store) :
    Exception("This store is private and requires an access code")

/* *****************************************************
 * search Store or get favouriteStore
 * *****************************************************/
class StoresFromSearchOrFavoritesInteractor(private val storeRepository: StoreRepository) {
    fun execute(
        isStoreSearch: Boolean = true,
        searchQuery: StoreRepository.Query?
    ): Single<List<Store>> {
        return when {
            isStoreSearch && searchQuery == null -> Single.error(
                Throwable("searchQuery can't be null when searching")
            )

            isStoreSearch && searchQuery != null -> storeRepository.searchStores(searchQuery)
            else -> storeRepository.getStoresHistoryForUser()
        }
    }
}
