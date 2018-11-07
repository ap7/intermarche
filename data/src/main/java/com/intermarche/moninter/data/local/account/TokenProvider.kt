package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.OnlinePreferences
import net.openid.appauth.AuthorizationService
import timber.log.Timber
import java.util.concurrent.CountDownLatch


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
        val startSignal = CountDownLatch(1)
        if (authStateManager.currentState.needsTokenRefresh) {
            Timber.d("Need refresh token")
            try {
                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { accessToken, idToken, authException ->
                    if (authException != null) {
                        Timber.e(authException, "Error when refreshing token")
                    } else {
                        authStateManager.saveCurrent()
                    }
                    startSignal.countDown()
                }
            } catch (e: Exception) {
                Timber.e(e)
                startSignal.countDown()
            }
        } else {
            Timber.d("Don't need refresh token")
            startSignal.countDown()
        }
        startSignal.await()
    }
}

class OldAuthenticationTokenProvider(private val onlinePreferences: OnlinePreferences) : TokenProvider {
    override fun getAccessToken(forceNewToken: Boolean) = if (onlinePreferences.containsAuthProfile()) onlinePreferences.getAuthProfile()?.accessToken else null
}
