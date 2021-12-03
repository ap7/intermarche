package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.log.ExceptionReporter
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException.TYPE_GENERAL_ERROR
import net.openid.appauth.AuthorizationService
import timber.log.Timber


class ItmConnectTokenProvider(
        private val authStateManager: AuthStateManager,
        private val authorizationService: AuthorizationService,
        private val reporter: ExceptionReporter) : TokenProvider() {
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

    override fun refreshToken(forceRefresh: Boolean, traceId: String?, rcId: String?) {
        if (forceRefresh) {
            authStateManager.currentState.needsTokenRefresh = true
        }
        refreshTokenIfNeeded(traceId, rcId)
    }

    override fun getAccessToken(): String? {
        if (authStateManager.currentState.needsTokenRefresh || isTokenExpired()) {
            needRefresh = true
            return null
        } else {
            return authStateManager.currentState.accessToken
        }
    }

    var numberOfFail = 0

    companion object {
        const val NETWORK_ERROR_TYPE = TYPE_GENERAL_ERROR
        const val NETWORK_ERROR_CODE = 3
    }

    override fun signOut() {
        numberOfFail = 0
        authStateManager.currentState.needsTokenRefresh = false
        authStateManager.removeAuthState()
    }

    @Synchronized
    private fun refreshTokenIfNeeded(traceId: String?, rcId: String?) {
        if (numberOfFail >= numberRetryFail) {
            signOut()
            return
        }
        if ((authStateManager.currentState.needsTokenRefresh || isTokenExpired()) && !authStateManager.currentState.refreshToken.isNullOrBlank()) {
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
                                kotlin.runCatching {
                                    reporter.reportException(NeedReLoggingException("Session expirée rcId : $rcId traceId : $traceId authException : $authException authState : ${authStateManager.currentState.jsonSerializeString()}"))
                                }
                                signOut()
                                return@performActionWithFreshTokens
                            } else {
                                refreshTokenIfNeeded(traceId, rcId)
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
