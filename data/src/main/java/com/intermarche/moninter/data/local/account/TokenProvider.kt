package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import net.openid.appauth.AuthorizationException.TYPE_GENERAL_ERROR
import net.openid.appauth.AuthorizationService
import timber.log.Timber


class ItmConnectTokenProvider(val authStateManager: AuthStateManager, private val authorizationService: AuthorizationService, needReLoggingListener: ((String?) -> Unit)) : TokenProvider(needReLoggingListener) {
    override fun refreshToken(forceRefresh: Boolean, traceId: String?) {
        if (forceRefresh) {
            authStateManager.currentState.needsTokenRefresh = true
        }
        refreshTokenIfNeeded(traceId)
    }

    override fun getAccessToken(): String? {
        return if (authStateManager.containsState()) {
            if (authStateManager.currentState.needsTokenRefresh) {
                needRefresh = true
                return null
            }
            authStateManager.currentState.accessToken
        } else {
            null
        }
    }

    var numberOfFail = 0

    companion object {
        const val NETWORK_ERROR_TYPE = TYPE_GENERAL_ERROR
        const val NETWORK_ERROR_CODE = 3
    }


    private fun refreshTokenIfNeeded(traceId: String?) {
        if (authStateManager.currentState.needsTokenRefresh) {
            Timber.d("Need refresh token")
            try {
                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { accessToken, idToken, authException ->
                    Timber.e("token test is refreshed $accessToken $authException")
                    Timber.e("refreshTokenIfNeeded Ended")
                    needRefresh = false
                    onEndRefresh?.invoke()
                    if (authException != null) {

                        Timber.e(authException, "Error when refreshing token")
                        if (!(authException.type == NETWORK_ERROR_TYPE && authException.code == NETWORK_ERROR_CODE)) {
                            numberOfFail += 1
                            if (numberOfFail >= numberRetryFail) {
                                needReLoggingListener?.invoke(traceId)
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
