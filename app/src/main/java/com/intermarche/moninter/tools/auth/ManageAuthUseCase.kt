package com.intermarche.moninter.tools.auth

import android.net.Uri
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.AUTHORIZATION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.END_SESSION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.REGISTRATION_ENDPOINT
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.TOKEN_ENDPOINT
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import io.reactivex.Single
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationServiceConfiguration

class ManageAuthUseCase(
    private val authStateManager: AuthStateManager,
    private val syncAccountService: SyncAccountService,
    private val urlEnvConfig: UrlEnvConfig,
) {

    companion object {
        const val AUTH_CLIENT_ID = "android"
        const val AUTH_CLIENT_ID_FOR_REALM_CUSTOMERS = "mobile-android"
        const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
        const val AUTHORIZATION_ENDPOINT = "/protocol/openid-connect/auth"
        const val TOKEN_ENDPOINT = "/protocol/openid-connect/token"
        const val END_SESSION_ENDPOINT = "/protocol/openid-connect/logout"
        const val REGISTRATION_ENDPOINT = "/clients-registrations/openid-connect"
        const val CONNECT_WITH_GOOGLE_PARAM = "google"
        const val CONNECT_WITH_APPLE_PARAM = "apple"
        const val CONNECT_WITH_PROVIDER_PARAM_KEY = "kc_idp_hint"
        const val ITM_CONNECT_SCOPE = "openid"
    }

    fun updateServiceConfiguration(): AuthorizationServiceConfiguration {
        val baseUrl = if (FeatureFlippingConfig.isRealmCustomersEnabled()) {
            urlEnvConfig.itmConnectWithSocialLoginBaseUrl
        } else {
            urlEnvConfig.itmConnectBaseUrl
        }
        return createWithItmConfig(baseUrl).also {
            authStateManager.replace(AuthState(it))
        }
    }

    fun loadDataOnConnect(): Single<Account> {
        return syncAccountService.syncUserInfo()
    }
}

private fun createWithItmConfig(baseUrl: String) = AuthorizationServiceConfiguration(
    baseUrl.toOpenidUri(AUTHORIZATION_ENDPOINT),
    baseUrl.toOpenidUri(TOKEN_ENDPOINT),
    baseUrl.toOpenidUri(REGISTRATION_ENDPOINT),
    baseUrl.toOpenidUri(END_SESSION_ENDPOINT),
)

private fun String.toOpenidUri(path: String): Uri = Uri.parse("$this$path")
