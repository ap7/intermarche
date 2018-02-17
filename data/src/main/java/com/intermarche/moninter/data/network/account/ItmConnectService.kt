package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toStore
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import io.reactivex.Completable

class ItmConnectService(private val accountService: AccountService,
                        private val storeApi: StoreApi,
                        private val onlinePreferences: OnlinePreferences,
                        private val localPreferences: LocalPreferences,
                        private val gson: Gson,
                        private val authStateManager: AuthStateManager) {

    fun loadUserInfo(): Completable {
        val accountId = gson.fromJson(authStateManager.currentState.accessToken!!.decodeJwt(), AuthTokenJson::class.java).accountId
        return accountService.getAccount(accountId)
                .doOnSuccess { account ->
                    onlinePreferences.saveAccount(account)
                    onlinePreferences.saveAuthProfile(AuthProfile(authStateManager.currentState.accessToken!!, accountId))
                }
                .flatMap { onlineAccount -> storeApi.storeDetails(onlineAccount.storeId!!).map { it.toStore() } }
                .doOnSuccess { store -> localPreferences.saveDriveStore(store) }
                .doOnError {
                    onlinePreferences.removeAuthProfile()
                    onlinePreferences.removeAccount()
                    authStateManager.removeAuthState()
                }
                .toCompletable()
    }
}
