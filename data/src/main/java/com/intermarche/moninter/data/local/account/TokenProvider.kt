package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.OnlinePreferences
import net.openid.appauth.AuthorizationService
import timber.log.Timber


class ItmConnectTokenProvider(val authStateManager: AuthStateManager, private val authorizationService: AuthorizationService) : TokenProvider {
    override fun getAccessToken(forceNewToken: Boolean): String? {
        return if (authStateManager.containsState()) {
            if (forceNewToken) authStateManager.currentState.needsTokenRefresh = true
            refreshTokenIfNeeded()
            authStateManager.currentState.accessToken
        } else
            null
    }


    private fun refreshTokenIfNeeded() {
        if (authStateManager.currentState.needsTokenRefresh) {
            Timber.d("Need refresh token")
            try {
                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { accessToken, idToken, authException ->
                    if (authException != null) {

                        Timber.e(authException, "Error when refreshing token")
                        return@performActionWithFreshTokens
                    } else {
                        authStateManager.saveCurrent()
                    }
                }
            } catch (e: Exception) {
                Timber.e(e)
            }
        } else {
            Timber.d("Don't need refresh token")
            return
        }
    }
}

class OldAuthenticationTokenProvider(private val onlinePreferences: OnlinePreferences) : TokenProvider {
    override fun getAccessToken(forceNewToken: Boolean) = if (onlinePreferences.containsAuthProfile()) onlinePreferences.getAuthProfile()?.accessToken else null
}
