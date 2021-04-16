package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException.TYPE_GENERAL_ERROR
import net.openid.appauth.AuthorizationService
import timber.log.Timber


class ItmConnectTokenProvider(val authStateManager: AuthStateManager, private val authorizationService: AuthorizationService, needReLoggingListener: (String?, Exception?) -> Unit) : TokenProvider(needReLoggingListener) {
    override fun isUserConnected(): Boolean {
        return authStateManager.containsState()
    }

    override fun isTokenExpired(): Boolean {
        val accessTokenExpirationTime = authStateManager.currentState.accessTokenExpirationTime
        if (accessTokenExpirationTime != null) {
            return accessTokenExpirationTime <= (System.currentTimeMillis() - AuthState.EXPIRY_TIME_TOLERANCE_MS)
        }
        return false
    }

    override fun refreshToken(forceRefresh: Boolean, traceId: String?) {
        if (forceRefresh) {
            authStateManager.currentState.needsTokenRefresh = true
        }
        refreshTokenIfNeeded(traceId)
    }

    override fun getAccessToken(): String? {
        if (authStateManager.currentState.needsTokenRefresh || isTokenExpired()) {
            needRefresh = true
        }
        return authStateManager.currentState.accessToken

    }

    var numberOfFail = 0

    companion object {
        const val NETWORK_ERROR_TYPE = TYPE_GENERAL_ERROR
        const val NETWORK_ERROR_CODE = 3
    }

    private fun signOut(traceId: String?, e: Exception? = null) {
        numberOfFail = 0
        authStateManager.currentState.needsTokenRefresh = false
        authStateManager.removeAuthState()
        needReLoggingListener?.invoke(traceId, e)
    }

    @Synchronized
    private fun refreshTokenIfNeeded(traceId: String?) {
        if (numberOfFail >= numberRetryFail) {
            signOut(traceId)
            return
        }
        if (authStateManager.currentState.needsTokenRefresh || isTokenExpired()) {
            Timber.d("Need refresh token")
            try {
                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { accessToken, idToken, authException ->
                    Timber.e("token test is refreshed $accessToken $authException")
                    Timber.e("refreshTokenIfNeeded Ended")
                    needRefresh = false
                    onEndRefresh?.invoke()
                    if (authException != null) {
                        if (!(authException.type == NETWORK_ERROR_TYPE && authException.code == NETWORK_ERROR_CODE)) {
                            numberOfFail += 1
                            Timber.e("numberOfFail $numberOfFail")
                            Timber.e("error Refresh Token $authException")
                            if (numberOfFail >= numberRetryFail) {
                                signOut(traceId, authException)
                                return@performActionWithFreshTokens
                            } else {
                                refreshTokenIfNeeded(traceId)
                            }
                        }
                        return@performActionWithFreshTokens
                    } else {
                        numberOfFail = 0
                        authStateManager.saveCurrent()
                    }
                }
            } catch (e: Exception) {
                onEndRefresh?.invoke()
                numberOfFail += 1
                Timber.e(e)
            }
        } else {
            onEndRefresh?.invoke()
            numberOfFail = 0
            Timber.d("Don't need refresh token")
            return
        }
    }
}
