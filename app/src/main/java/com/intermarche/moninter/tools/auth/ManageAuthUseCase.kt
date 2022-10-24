package com.intermarche.moninter.tools.auth

import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.AUTHORIZATION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.END_SESSION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.REGISTRATION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.TOKEN_ENDPOINT
import io.reactivex.Completable
import io.reactivex.Single
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationServiceConfiguration

class ManageAuthUseCase(
    private val authStateManager: AuthStateManager,
    private val syncAccountService: SyncAccountService,
    private val itmConnectBaseUrl: String,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository
) {

    companion object {
        val AUTH_CLIENT_ID = if (BuildConfig.FLAVOR == "pt") "mobile-android" else "android"
        const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
        const val AUTHORIZATION_ENDPOINT = "/protocol/openid-connect/auth"
        const val TOKEN_ENDPOINT = "/protocol/openid-connect/token"
        const val END_SESSION_ENDPOINT = "/protocol/openid-connect/logout"
        const val REGISTRATION_ENDPOINT = "/clients-registrations/openid-connect"
    }

    fun updateServiceConfiguration(): Single<AuthorizationServiceConfiguration> =
        Single.fromCallable {
            createWithItmConfig(itmConnectBaseUrl).also {
                authStateManager.replace(AuthState(it))
            }
        }

    fun loadDataOnConnect(): Completable {
        return syncAccountService.syncUserInfo()
            .doOnComplete { cartsSyncerJobsRepository.notifyChange() }
    }
}

private fun createWithItmConfig(baseUrl: String) = AuthorizationServiceConfiguration(
    baseUrl.toOpenidUri(AUTHORIZATION_ENDPOINT),
    baseUrl.toOpenidUri(TOKEN_ENDPOINT),
    baseUrl.toOpenidUri(REGISTRATION_ENDPOINT),
    baseUrl.toOpenidUri(END_SESSION_ENDPOINT),
)

private fun String.toOpenidUri(path: String): Uri = Uri.parse("$this$path")
