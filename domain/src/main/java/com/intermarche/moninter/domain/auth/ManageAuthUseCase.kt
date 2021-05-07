package com.intermarche.moninter.domain.auth


import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single

class ManageAuthUseCase(
        private val authRepository: AuthRepository,
        private val authStateManager: AuthStateRepository,
        private val syncAccountService: SyncAccountService,
        private val cartSyncer: ShoppingCartSyncer,
        private val onlinePreferences: OnlinePreferences
){

    companion object {
        const val AUTH_CLIENT_ID = "red-mobile"
        const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
    }

    fun updateServiceConfiguration(): Single<AuthServiceConfiguration> {
        return authRepository.fetchServiceConfiguration().map {
            it.also { authStateManager.updateServiceConfig(it) }
        }
    }

    fun updateAuthConfig(): Completable {
        return authRepository.fetchServiceConfiguration()
                .map { authStateManager.updateServiceConfig(it) }
                .toCompletable()
    }

    fun loadDataOnConnect(): Completable {
        return syncAccountService.syncUserInfo()
            .doOnComplete { cartSyncer.notifyChange() }
    }

    fun getEndSessionUrl(): String? {
        return authStateManager.getEndSessionUrl()
    }

    fun shouldSignout(): Observable<Unit> {
        return authStateManager.isAuthorized()
                .distinctUntilChanged()
                .filter { !it && onlinePreferences.containsAccount() }.map { Unit }
    }
}
