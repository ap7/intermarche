package com.intermarche.moninter.domain.auth


import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import io.reactivex.Completable
import io.reactivex.Single

class ManageAuthUseCase(
        private val authRepository: AuthRepository,
        private val authStateManager: AuthStateRepository,
        private val syncAccountService: SyncAccountService,
        private val cartSyncer: ShoppingCartSyncer,
        private val localPreferences: LocalPreferences
) {

    companion object {
        const val AUTH_CLIENT_ID = "red-mobile"
        const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
    }

    fun updateServiceConfiguration(): Single<AuthServiceConfiguration> {
        checkItmCache()
        return authRepository.fetchServiceConfiguration().map {
            it.also { authStateManager.updateServiceConfig(it) }
        }
    }

    fun updateAuthConfig(): Completable {
        checkItmCache()
        return authRepository.fetchServiceConfiguration()
                .map { authStateManager.updateServiceConfig(it) }
                .toCompletable()
    }

    fun loadDataOnConnect(): Completable {
        return syncAccountService.syncUserInfo()
                .doOnComplete { cartSyncer.notifyChange() }
    }

    private fun checkItmCache() {
        if (!localPreferences.useItmCache()) {
            authRepository.deleteCache()
            localPreferences.setUseItmCache(true)
        }
    }

}
