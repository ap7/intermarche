package com.intermarche.moninter.domain.store.user

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class UserStoresManager(private val userLocalStoreRepository: UserLocalStoreRepository,
                        private val storeRepository: StoreRepository,
                        private val onlinePreferences: OnlinePreferences,
                        private val accountService: AccountService) {

    private val onNewLocalStorage = BehaviorSubject.createDefault(Unit)

    fun observeStoreStatus(): Observable<StoreStatus> = Observables.combineLatest(onlinePreferences.observeAccount(), onNewLocalStorage)
            .switchMapSingle { (optAccount, _) ->
                getStoreStatus(optAccount.value)
                        .onErrorReturn { StoreStatusUnknown(it) }
            }

    fun getStoreOrError(): Single<Store> = getStoreStatus(onlinePreferences.getAccount()).flatMap { status ->
        when (status) {
            is StorePresent -> Single.just(status.store)
            else -> Single.error(StoreStatusException(status))
        }
    }

    /**
     * Save store to local storage and to RCU if necessary
     */
    fun saveStore(store: Store): Completable =
            saveToServerIfNecessary(store)
                    .doOnComplete {
                        if (saveToLocalStorageIfNecessary(store)) {
                            onNewLocalStorage.onNext(Unit)
                        }
                    }

    /* ****************************************
     * Internal implementation
     * ****************************************/

    private fun getStoreStatus(account: Account?): Single<StoreStatus> {

        Timber.e("is account null : $account")
        val favStoreId = account?.storeId
        val driveStoreId = account?.driveStoreId

        return when {
            account == null -> manageNoAccount()
            driveStoreId != null && favStoreId != null -> manageDriveAndFavPresent(driveStoreId, favStoreId)
            driveStoreId == null && favStoreId != null -> manageFavOnlyPresent(favStoreId)
            driveStoreId != null && favStoreId == null -> manageDriveOnlyPresent(driveStoreId)
            else -> manageDriveAndFavAbsent()
        }.map { storeStatus ->
            val localStore = userLocalStoreRepository.getLocalStore()
            when {
                localStore == null -> storeStatus
                storeStatus is StorePresent && storeStatus.store.id == localStore.id -> storeStatus
                storeStatus is StorePresent && storeStatus.store.id != localStore.id -> UserShouldChooseBetween(listOf(storeStatus.store, localStore))
                storeStatus is UserShouldChooseBetween
                        && !storeStatus.stores.any { store -> store.id == localStore.id } -> UserShouldChooseBetween(storeStatus.stores.plus(localStore))
                else ->
                    storeStatus
            }

        }.doAfterSuccess { storeStatus ->
            if (storeStatus is StorePresent) saveToLocalStorageIfNecessary(storeStatus.store)
        }
    }

    private fun manageNoAccount(): Single<StoreStatus> {
        val localStore = userLocalStoreRepository.getLocalStore()
        return if (localStore != null) Single.just(StorePresent(localStore))
        else Single.just(UserShouldChoose)
    }

    private fun manageDriveAndFavPresent(driveStoreId: String, favStoreId: String): Single<StoreStatus> {
        return getStore(driveStoreId).flatMap<StoreStatus> { driveStore ->
            if (driveStore.eCommerceIsAvailable()) {
                if (driveStore.id == favStoreId) {
                    Single.just(StorePresent(driveStore))
                } else {
                    getStore(favStoreId).flatMap { favStore ->
                        if (favStore.eCommerceIsAvailable()) {
                            Single.just(UserShouldChooseBetween((listOf(driveStore, favStore))))
                        } else {
                            Single.just(StorePresent(favStore))
                        }
                    }
                }
            } else {
                updateAccount(favStoreId = driveStoreId).andThen(Single.just(StorePresent(driveStore)))

            }
        }

    }

    private fun manageFavOnlyPresent(favStoreId: String): Single<StoreStatus> {
        return getStore(favStoreId).flatMap<StoreStatus> { favStore ->
            if (favStore.eCommerceIsAvailable()) {
                updateAccount(driveStoreId = favStoreId).andThen(Single.just(StorePresent(favStore)))
            } else {
                Single.just(StorePresent(favStore))
            }

        }
    }

    private fun manageDriveOnlyPresent(driveStoreId: String): Single<StoreStatus> {
        return getStore(driveStoreId).flatMap<StoreStatus> { driveStore ->
            updateAccount(favStoreId = driveStoreId).andThen(Single.just(StorePresent(driveStore)))
        }

    }

    private fun manageDriveAndFavAbsent(): Single<StoreStatus> {
        val localStore = userLocalStoreRepository.getLocalStore()
        return when {
            localStore != null && localStore.eCommerceIsAvailable() -> {
                updateAccount(favStoreId = localStore.id, driveStoreId = localStore.id).andThen(Single.just<StoreStatus>(StorePresent(localStore)))
            }
            localStore != null -> {
                updateAccount(favStoreId = localStore.id).andThen(Single.just<StoreStatus>(StorePresent(localStore)))
            }
            else -> Single.just(UserShouldChoose)
        }
    }


    private fun updateAccount(driveStoreId: String? = null, favStoreId: String? = null): Completable {
        return onlinePreferences.getAuthProfile()?.accountId?.let {
            accountService.updateAccount(it, AccountRequestBuilder.createAccount {
                storeId = favStoreId
                this.driveStoreId = driveStoreId
            })
        } ?: Completable.error(IllegalStateException("Auth should be present"))
    }

    private fun getStore(storeId: String): Single<Store> {
        userLocalStoreRepository.getLocalStore()?.let { if (it.id == storeId) return Single.just(it) }
        return storeRepository.getStoreDetails(storeId)
    }

    private fun saveToServerIfNecessary(store: Store): Completable {
        val authProfile = onlinePreferences.getAuthProfile()
        val account = onlinePreferences.getAccount()
        return when {
            authProfile == null && account == null -> Completable.complete()
            account != null && account.storeId == store.id && !store.eCommerceIsAvailable() -> Completable.complete()
            authProfile != null && account != null ->
                accountService.updateAccount(authProfile.accountId,
                                             AccountRequestBuilder.createAccount {
                                                 if (store.eCommerceIsAvailable()) {
                                                     this.storeId = store.id
                                                     this.driveStoreId = store.id
                                                 } else
                                                     this.storeId = store.id

                                             })
            else -> Completable.error(IllegalStateException("AuthProfile and account should be null or non-null simultaneously."))
        }
    }

    private fun saveToLocalStorageIfNecessary(store: Store): Boolean {
        val localStoreId = userLocalStoreRepository.getLocalStore()?.id
        if (localStoreId != store.id) {
            userLocalStoreRepository.saveLocalStore(store)
            return true
        }
        return false
    }

}
