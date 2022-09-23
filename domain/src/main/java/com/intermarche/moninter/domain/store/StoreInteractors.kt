package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Single

/**
 * Save the user's drive store. Depending on whether the user is authenticated or not, this will also trigger a sync.
 */
class SaveUserDriveStoreInteractor(
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val cartSyncer: ShoppingCartSyncer,
    private val storeRepository: StoreRepository
) {

    fun execute(
        driveStore: Store,
        onComplete: (() -> Unit)? = null,
        ignorePrivatePdv: Boolean = false
    ): Completable {
        if (driveStore.isPrivate && !userProfile.hasAccessToStore(driveStore.id) &&
            !ignorePrivatePdv
        ) {
            return Completable.error(PrivateStoreException())
        }

        return storesManager.saveStore(driveStore).doOnComplete {
            onComplete?.invoke()
            cartSyncer.notifyChange()
        }
    }

    fun saveStoreLocally(store: Store): Completable {
        if (store.isPrivate && !userProfile.hasAccessToStore(store.id)) {
            return Completable.error(PrivateStoreException())
        }

        return storesManager.saveStoreToLocalStorage(store).doOnComplete {
            cartSyncer.notifyChange()
        }
    }

    fun execute(storeId: String): Completable = storeRepository.getStoreDetails(storeId)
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
        return storeRepository.getStoreDetails(loyaltyStoreId)
            .doOnSuccess { loyaltyStore -> userProfile.saveLoyaltyStore(loyaltyStore) }
            .ignoreElement()
    }
}

/**
 * Get store's next time slot
 */
@Suppress("TooGenericExceptionCaught", "SwallowedException")
class StoreNextTimeSlotInteractor(
    private val storeRepository: StoreRepository
) {
    suspend fun getNextTimeSlots(
        storeId: String?,
        forceReload: Boolean = false
    ): List<NextTimeSlot> {
        return storeId?.let { id ->
            storeRepository.getNextTimeSlot(id, forceReload).getOrDefault(emptyList())
        } ?: kotlin.run {
            emptyList()
        }
    }
}

class PrivateStoreException : Exception("This store is private and requires an access code")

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
