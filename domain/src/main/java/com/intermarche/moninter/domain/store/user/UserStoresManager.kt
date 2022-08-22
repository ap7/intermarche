package com.intermarche.moninter.domain.store.user

import android.annotation.SuppressLint
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.CANCELED
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class UserStoresManager(
    private val userLocalStoreRepository: UserLocalStoreRepository,
    private val storeRepository: StoreRepository,
    private val onlinePreferences: OnlinePreferences,
    private val loyaltyRepository: LoyaltyRepository,
    private val accountService: AccountService
) {

    private val onNewLocalStorage = BehaviorSubject.createDefault(Unit)

    fun observeStoreStatus(
        forceLoad: Boolean = false,
        updateStoreInfo: Boolean = false
    ): Observable<StoreStatus> =
        Observables.combineLatest(onlinePreferences.observeAccount(), onNewLocalStorage)
            .switchMapSingle { (optAccount, _) ->
                getStoreStatus(optAccount.value, forceLoad, updateStoreInfo)
                    .onErrorReturn {
                        if (it is StoreStatusException) throw it else StoreStatusUnknown(
                            it
                        )
                    }
            }

    fun observeStoreStatusSafe(
        forceLoad: Boolean = false,
        updateStoreInfo: Boolean = false
    ): Observable<Optional<StorePresent>> {
        return Observables.combineLatest(onlinePreferences.observeAccount(), onNewLocalStorage)
            .flatMapSingle { (optAccount, _) ->
                getStoreStatus(optAccount.value, forceLoad, updateStoreInfo)
                    .map {
                        if (it is StorePresent) Optional(it) else empty()
                    }
                    .onErrorReturn {
                        Timber.e(it.toString())
                        empty()
                    }
            }
    }

    fun getStoreOrError(forceLoad: Boolean = false): Single<Store> =
        getStoreStatus(onlinePreferences.getAccount(), forceLoad).flatMap { status ->
            when (status) {
                is StorePresent -> Single.just(status.store)
                else -> Single.error(StoreStatusException(status))
            }
        }

    fun getStoreSafe(): Single<Optional<Store>> {
        return getStoreStatus(onlinePreferences.getAccount()).flatMap { status ->
            when (status) {
                is StorePresent -> Single.just(Optional(status.store))
                else -> Single.just(empty())
            }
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

    fun saveStoreToLocalStorage(store: Store): Completable {
        return Completable.fromCallable {
            if (saveToLocalStorageIfNecessary(store)) {
                onNewLocalStorage.onNext(Unit)
            }
        }
    }

/* ****************************************
 * Internal implementation
 * ****************************************/

    @SuppressLint("CheckResult")
    private fun getStoreStatus(
        account: Account?,
        forceLoad: Boolean = false,
        updateStoreInfo: Boolean = false
    ): Single<StoreStatus> {
        val accountStoreId = account?.storeId
        val localStore = userLocalStoreRepository.getLocalStore()
        return when {
            account == null -> manageNoAccount(forceLoad = forceLoad || updateStoreInfo)
            accountStoreId == null -> {
                manageNoStoreAccount()
            }
            forceLoad -> manageGetAccountStore(
                accountStoreId,
                checkLoyaltyStatus(account),
                forceLoad
            )
            localStore != null && accountStoreId == localStore.id -> {
                if (updateStoreInfo) {
                    Timber.e("updateStoreInfo")
                    storeRepository.getStoreDetails(localStore.id, forceLoad = true)
                        .map {
                            saveToLocalStorageIfNecessary(store = it, forceLoad = true)
                            it
                        }.onErrorReturn {
                            localStore
                        }
                } else {
                    Single.just(localStore)
                }.map {
                    StorePresent(
                        it,
                        checkLoyaltyStatus(account)
                    )
                }
            }
            localStore == null -> manageGetAccountStore(
                accountStoreId,
                checkLoyaltyStatus(account),
                forceLoad
            )
            else -> {
                manageLocalStoreAndAccountStore(
                    accountStoreId,
                    localStore,
                    checkLoyaltyStatus(account),
                    forceLoad
                )
            }
        }
    }

    @SuppressLint("CheckResult")
    private fun checkLoyaltyStatus(account: Account): LoyaltyException? {
        return if (account.storeLoyaltyStatus == false || account.loyaltyStatus == false) {
            loyaltyRepository.deleteLoyaltyCard(
                accountId = onlinePreferences.getAuthProfile()?.accountId
                    ?: "",
                firstName = account.firstName
                    ?: "",
                lastName = account.lastName,
                oldCartNumber = account.loyaltyCard?.cardNumber
                    ?: ""
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    {
                    },
                    {
                        Timber.e(it.toString())
                    }
                )
            LoyaltyException(type = CANCELED)
        } else null
    }

    private fun manageNoAccount(forceLoad: Boolean): Single<StoreStatus> {
        return userLocalStoreRepository.getLocalStore()?.let {
            if (forceLoad) manageGetAccountStore(it.id, null, true) else
                Single.just(StorePresent(it)) as Single<StoreStatus>
        } ?: Single.just(UserShouldChoose) as Single<StoreStatus>
    }

    private fun manageGetAccountStore(
        storeId: String,
        loyaltyException: LoyaltyException?,
        forceLoad: Boolean = false
    ): Single<StoreStatus> {
        return getStore(storeId, forceLoad).flatMap { store ->
            saveToLocalStorageIfNecessary(store = store, forceLoad = true)
            Single.just(StorePresent(store, loyaltyException))
        }
    }

    private fun manageNoStoreAccount(): Single<StoreStatus> {
        val localStore = userLocalStoreRepository.getLocalStore()
        return if (localStore == null) Single.just(UserShouldChoose)
        else {
            Single.just(StorePresent(localStore))
                .flatMap { single -> updateAccount(localStore.id).andThen(Single.just(single)) }
        }
    }

    // If 2 store different return userShouldChooseBetween
    private fun manageLocalStoreAndAccountStore(
        accountStoreId: String,
        localStore: Store,
        loyaltyException: LoyaltyException?,
        forceLoad: Boolean = false
    ): Single<StoreStatus> {
        return getStore(accountStoreId, forceLoad).flatMap { store: Store ->
            Single.just(UserShouldChooseBetween(listOf(localStore, store), loyaltyException))
        }
    }

    fun updateAccount(storeId: String? = null): Completable {
        return onlinePreferences.getAuthProfile()?.accountId?.let {
            accountService.updateAccount(
                it,
                AccountRequestBuilder.createAccountRequest {
                    this.storeId = storeId
                }
            )
        } ?: Completable.error(IllegalStateException("Auth should be present"))
    }

    fun getStore(storeId: String, forceLoad: Boolean = false): Single<Store> {
        if (!forceLoad) userLocalStoreRepository.getLocalStore()
            ?.let { if (it.id == storeId) return Single.just(it) }
        return storeRepository.getStoreDetails(storeId, forceLoad)
    }

    private fun saveToServerIfNecessary(store: Store): Completable {
        val authProfile = onlinePreferences.getAuthProfile()
        val account = onlinePreferences.getAccount()
        return when {
            authProfile == null && account == null -> Completable.complete()
            account != null && account.storeId == store.id && !store.eCommerceIsAvailable() -> Completable.complete()
            authProfile != null && account != null ->
                accountService.updateAccount(
                    authProfile.accountId,
                    AccountRequestBuilder.createAccountRequest {
                        if (store.eCommerceIsAvailable()) {
                            this.storeId = store.id
                        } else
                            this.storeId = store.id
                    }
                )
            else -> Completable.error(IllegalStateException("AuthProfile and account should be null or non-null simultaneously."))
        }
    }

    fun hasLocalStore() = userLocalStoreRepository.hasLocalStore()

    private fun saveToLocalStorageIfNecessary(store: Store, forceLoad: Boolean = false): Boolean {
        val localStoreId = userLocalStoreRepository.getLocalStore()?.id
        if (localStoreId != store.id || forceLoad) {
            userLocalStoreRepository.saveLocalStore(store)
            return true
        }
        return false
    }
}
