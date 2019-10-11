package com.intermarche.moninter.data.local.account

import com.apptentive.android.sdk.Apptentive.AuthenticationFailedListener
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.OnlinePreferences
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationException.TYPE_GENERAL_ERROR
import net.openid.appauth.AuthorizationService
import timber.log.Timber


class ItmConnectTokenProvider(val authStateManager: AuthStateManager, private val authorizationService: AuthorizationService, needReLoggingListener: (() -> Unit)) : TokenProvider(needReLoggingListener) {
    var numberOfFail = 0

    companion object {
        const val NETWORK_ERROR_TYPE = TYPE_GENERAL_ERROR
        const val NETWORK_ERROR_CODE = 3
    }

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
                        if (!(authException.type == NETWORK_ERROR_TYPE && authException.code == NETWORK_ERROR_CODE)) {
                            numberOfFail += 1
                            if (numberOfFail >= numberRetryFail) {
                                needReLoggingListener?.invoke()
                                return@performActionWithFreshTokens
                            }
                        }
                        return@performActionWithFreshTokens
                    } else {
                        numberOfFail = 0
                        authStateManager.saveCurrent()
                    }
                }
            } catch (e: Exception) {
                numberOfFail += 1
                Timber.e(e)
            }
        } else {
            numberOfFail = 0
            Timber.d("Don't need refresh token")
            return
        }
    }
}
