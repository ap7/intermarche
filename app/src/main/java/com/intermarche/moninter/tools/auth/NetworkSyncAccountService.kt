package com.intermarche.moninter.tools.auth

import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.network.account.AuthTokenJson
import com.intermarche.moninter.data.network.account.decodeJwt
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber

@Suppress("LongParameterList")
class NetworkSyncAccountService(
    private val accountService: AccountService,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson,
    private val authStateManager: AuthStateManager,
    private val userCacheService: UserCacheService,
) : SyncAccountService {

    @VisibleForTesting
    fun reloadUponTokenChanges(): Observable<Unit> =
        authStateManager.observeState()
            .flatMapMaybe { authState ->
                val authTokenJson = authState.accessToken?.toToken()
                authState.accessToken?.let { Maybe.just(authTokenJson) } ?: Maybe.empty()
            }
            .distinctUntilChanged()
            .flatMap { (accountId) ->
                if (onlinePreferences.containsAuthProfile() &&
                    (accountId != onlinePreferences.getAuthProfile()?.accountId)
                ) {
                    syncUserInfo(squashDataOnFailure = false)
                        .subscribeOn(ItmSchedulers.io())
                        .ignoreElement()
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

    override fun syncUserInfo(squashDataOnFailure: Boolean): Single<Account> {
        val accountId = authStateManager.currentState.accessToken?.toToken()?.accountId
        if (accountId == null) {
            Timber.w("No token on local device. Could not load user info.")
            return Single.error(IllegalStateException("No token was found for account reload"))
        }
        userCacheService.dropUserCache(accountId)
        return accountService.fetchAccount(accountId)
            .map { account ->
                // Save local data
                onlinePreferences.saveAccount(account)
                onlinePreferences.saveAuthProfile(
                    AuthProfile(accountId = accountId),
                )
                account
            }
    }

    private fun String.toToken(): AuthTokenJson =
        gson.fromJson(decodeJwt(), AuthTokenJson::class.java)
}
