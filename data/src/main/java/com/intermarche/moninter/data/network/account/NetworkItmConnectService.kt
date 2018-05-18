package com.intermarche.moninter.data.network.account

import android.support.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toStore
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.ItmConnectService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import timber.log.Timber

class NetworkItmConnectService(private val accountService: AccountService,
                               private val storeApi: StoreApi,
                               private val onlinePreferences: OnlinePreferences,
                               private val localPreferences: LocalPreferences,
                               private val gson: Gson,
                               private val authStateManager: AuthStateManager) : ItmConnectService {


    @VisibleForTesting
    fun reloadUponTokenChanges(): Observable<Unit> =
            authStateManager.observeState()
                    .flatMapMaybe { it.accessToken?.let { Maybe.just(it.toToken()) } ?: Maybe.empty() }
                    .distinctUntilChanged()
                    .flatMap { (accountId, storeId) ->
                        if (onlinePreferences.containsAuthProfile() && (accountId != onlinePreferences.getAuthProfile()?.accountId || storeId != onlinePreferences.getAccount()?.storeId)) {
                            loadUserInfo(squashDataOnFailure = false)
                                    .subscribeOn(ItmSchedulers.io())
                                    .onErrorComplete()
                                    .toObservable()
                        } else {
                            Observable.empty<Unit>()
                        }
                    }


    init {
        reloadUponTokenChanges()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }


    override fun loadUserInfo(squashDataOnFailure: Boolean): Completable {
        val accountId = authStateManager.currentState.accessToken?.toToken()?.accountId
        if (accountId == null) {
            Timber.w("No token on local device. Could not load user info.")
            return Completable.error(IllegalStateException("No token was found for account reload"))
        }
        return accountService.getAccount(accountId)
                .doOnSuccess { account ->
                    // Save local data
                    onlinePreferences.saveAccount(account)
                    onlinePreferences.saveAuthProfile(AuthProfile(authStateManager.currentState.accessToken!!, accountId))
                }
                .flatMapCompletable { account ->
                    // Then sync drive and loyalty stores.
                    val onlineStoreId = account.storeId
                    val localStoreId = localPreferences.getDriveStore()?.id

                    val toComplete = mutableListOf<Completable>()
                    when {
                        onlineStoreId != null -> toComplete += fetchStoreToDisk(onlineStoreId)
                        localStoreId != null -> toComplete += trySaveLocalStoreToServer(accountId, localStoreId)
                    }
                    account.loyaltyCard?.storeId?.let { accountLoyaltyStoreId ->
                        if (onlinePreferences.containsLoyaltyStore() && onlinePreferences.getLoyaltyStore()?.id != accountLoyaltyStoreId) {
                            onlinePreferences.removeLoyaltyStore()
                        }
                        toComplete += tryFetchLoyaltyStoreToDisk(accountLoyaltyStoreId)
                    }

                    Completable.merge(toComplete)
                }
                .doOnError {
                    if (squashDataOnFailure) {
                        onlinePreferences.removeAuthProfile()
                        onlinePreferences.removeAccount()
                        authStateManager.removeAuthState()
                    }
                }
    }

    /**
     * Fetch store to local disk (store details -> local user preferences)
     */
    private fun fetchStoreToDisk(onlineStoreId: String): Completable =
            storeApi.storeDetails(onlineStoreId)
                    .map { it.toStore() }
                    .doOnSuccess(localPreferences::saveDriveStore)
                    .toCompletable()

    /**
     * Safely save local store to server. Never fails.
     */
    private fun trySaveLocalStoreToServer(accountId: String, localStoreId: String): Completable =
            accountService.updateAccount(accountId,
                                         AccountRequestBuilder.createAccount {
                                             storeId = localStoreId
                                         })
                    .doOnError(Timber::e)
                    .onErrorComplete()

    private fun tryFetchLoyaltyStoreToDisk(storeId: String): Completable =
            storeApi.storeDetails(storeId)
                    .map { it.toStore() }
                    .doOnSuccess(onlinePreferences::saveLoyaltyStore)
                    .toCompletable()
                    .doOnError(Timber::e)
                    .onErrorComplete()

    private fun String.toToken(): AuthTokenJson = gson.fromJson(decodeJwt(), AuthTokenJson::class.java)
}

