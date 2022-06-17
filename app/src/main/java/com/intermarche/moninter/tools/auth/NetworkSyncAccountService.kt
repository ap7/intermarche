package com.intermarche.moninter.tools.auth

import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.network.account.AuthTokenJson
import com.intermarche.moninter.data.network.account.decodeJwt
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.ExceptionReporter
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import timber.log.Timber

@Suppress("LongParameterList")
class NetworkSyncAccountService(
    private val accountService: AccountService,
    private val cartSyncer: ShoppingCartSyncer,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson,
    private val authStateManager: AuthStateManager,
    private val userCacheService: UserCacheService,
    private val userSession: UserSession,
    private val batchTagSender: BatchTagSender,
    private val reporter: ExceptionReporter
) : SyncAccountService {

    @VisibleForTesting
    fun reloadUponTokenChanges(): Observable<Unit> =
        authStateManager.observeState()
            .flatMapMaybe { authState ->
                val authTokenJson = authState.accessToken?.toToken()
                authTokenJson?.accountId?.let { batchTagSender.sendRcuId(it) }
                authState.accessToken?.let { Maybe.just(authTokenJson) } ?: Maybe.empty()
            }
            .distinctUntilChanged()
            .flatMap { (accountId, storeId) ->
                if (onlinePreferences.containsAuthProfile() && (accountId != onlinePreferences.getAuthProfile()?.accountId || storeId != onlinePreferences.getAccount()?.storeId)) {
                    syncUserInfo(squashDataOnFailure = false)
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

    override fun syncUserInfo(squashDataOnFailure: Boolean): Completable {
        val accountId = authStateManager.currentState.accessToken?.toToken()?.accountId
        if (accountId == null) {
            Timber.w("No token on local device. Could not load user info.")
            return Completable.error(IllegalStateException("No token was found for account reload"))
        }
        userCacheService.dropUserCache(accountId)
        return accountService.fetchAccount(accountId)
            .doOnSuccess { account ->
                // Save local data
                onlinePreferences.saveAccount(account)
                onlinePreferences.saveAuthProfile(
                    AuthProfile(
                        authStateManager.currentState.accessToken!!,
                        accountId
                    )
                )
                cartSyncer.notifyChange()
            }
            .doOnError {
                if (squashDataOnFailure) {
                    kotlin.runCatching {
                        reporter.reportException(FetchAccountFailAfterLogin(it))
                    }
                    userSession.signOut()
                }
            }.ignoreElement()
    }

    private fun String.toToken(): AuthTokenJson =
        gson.fromJson(decodeJwt(), AuthTokenJson::class.java)
}

class FetchAccountFailAfterLogin(val throwable: Throwable) : Exception(throwable)
