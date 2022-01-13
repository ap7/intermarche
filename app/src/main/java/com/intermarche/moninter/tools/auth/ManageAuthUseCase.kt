package com.intermarche.moninter.tools.auth

import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import io.reactivex.Completable
import io.reactivex.Single
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationServiceConfiguration

class ManageAuthUseCase(
    private val authStateManager: AuthStateManager,
    private val syncAccountService: SyncAccountService,
    private val itmConnectDiscoveryUrl: String,
    private val cartSyncer: ShoppingCartSyncer
) {

    companion object {
        val AUTH_CLIENT_ID = if (BuildConfig.FLAVOR == "pt") "mobile-android" else "red-mobile"
        const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
    }

    fun updateServiceConfiguration(): Single<AuthorizationServiceConfiguration> {
        return fetchServiceConfiguration()
    }

    fun loadDataOnConnect(): Completable {
        return syncAccountService.syncUserInfo()
            .doOnComplete { cartSyncer.notifyChange() }
    }

    private fun fetchServiceConfiguration(): Single<AuthorizationServiceConfiguration> {
        return Single.create { emitter ->
            AuthorizationServiceConfiguration.fetchFromUrl(Uri.parse(itmConnectDiscoveryUrl)) { serviceConfiguration, authorizationException ->
                if (authorizationException == null && serviceConfiguration != null) {
                    serviceConfiguration.discoveryDoc?.docJson
                        ?.get("end_session_endpoint")?.toString()?.let {
                            authStateManager.saveEndSessionUrl(it)
                        }
                    authStateManager.replace(AuthState(serviceConfiguration))
                    emitter.onSuccess(serviceConfiguration)
                } else {
                    emitter.onError(Exception("failed to fetch auth configuration"))
                }
            }
        }
    }
}
