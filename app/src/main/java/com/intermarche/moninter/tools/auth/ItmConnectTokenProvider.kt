package com.intermarche.moninter.tools.auth

import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.RefreshTokenUnexpectedException
import com.intermarche.moninter.tools.log.ExceptionReporter
import kotlinx.coroutines.runBlocking
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationException.TYPE_GENERAL_ERROR
import net.openid.appauth.AuthorizationException.TYPE_OAUTH_TOKEN_ERROR
import net.openid.appauth.AuthorizationService
import timber.log.Timber
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class ItmConnectTokenProvider(
    private val authStateManager: AuthStateManager,
    private val authorizationService: AuthorizationService,
    private val reporter: ExceptionReporter,
) : TokenProvider() {

    private val lock = ReentrantLock()
    private val numberOfFail: AtomicInteger = AtomicInteger(0)

    companion object {
        const val NETWORK_ERROR_TYPE = TYPE_GENERAL_ERROR
        const val NETWORK_ERROR_CODE = 3
    }

    override fun isAuthorized(): Boolean = lock.withLock {
        authStateManager.currentState.isAuthorized
    }

    override fun hasInvalidTokens(): Boolean = lock.withLock {
        authStateManager.currentState.accessToken.isNullOrBlank() &&
            authStateManager.currentState.idToken.isNullOrBlank() &&
            authStateManager.currentState.refreshToken.isNullOrBlank()
    }

    override fun getRefreshToken(forceRefresh: Boolean, traceId: String?, rcId: String?): String? {
        lock.withLock {
            if (forceRefresh) {
                forceRefreshValue()
            }
            val currentToken = getFreshAccessTokenOrNull()
            if (currentToken == null) {
                refreshTokenIfNeeded(traceId = traceId, rcId = rcId)
            }
            return getFreshAccessTokenOrNull()
        }
    }

    private fun forceRefreshValue() {
        lock.withLock {
            authStateManager.currentState.needsTokenRefresh = true
        }
    }

    private fun getFreshAccessTokenOrNull(): String? =
        if (authStateManager.currentState.needsTokenRefresh) {
            null
        } else {
            authStateManager.currentState.accessToken
        }

    override fun signOut(): Unit = lock.withLock {
        authStateManager.currentState.needsTokenRefresh = false
        authStateManager.removeAuthState()
        numberOfFail.set(0)
    }

    private fun refreshTokenIfNeeded(traceId: String?, rcId: String?): Unit = lock.withLock {
        kotlin.runCatching {
            if (authStateManager.currentState.needsTokenRefresh &&
                !authStateManager.currentState.refreshToken.isNullOrBlank()
            ) {
                Timber.d("Need refresh token")
                val (accessToken, _, authException) = runBlocking {
                    runReFreshTokenSync(authorizationService, authStateManager.currentState)
                }
                Timber.e("token test is refreshed $accessToken $authException")
                if (authException == null) {
                    authStateManager.saveCurrent()
                    numberOfFail.set(0)
                } else {
                    Timber.e("numberOfFail $numberOfFail")
                    Timber.e("error Refresh Token $authException")
                    when (authException.toItmConnectException()) {
                        is ItmConnectAuthorizationException.Fatal -> {
                            reportRefreshTokenException(rcId, traceId, authException)
                            signOut()
                        }
                        // on fait rien si pas de network.
                        is ItmConnectAuthorizationException.NoNetwork -> {
                            // Nothing To do
                        }
                        is ItmConnectAuthorizationException.Retryable -> {
                            reportRefreshTokenException(
                                rcId,
                                traceId,
                                authException,
                            )
                            retryRefreshOrSignOut(traceId, rcId)
                        }
                    }
                }
            } else {
                numberOfFail.set(0)
            }
        }.onFailure {
            reportRefreshTokenUnexpectedException(
                rcId = rcId,
                traceId = traceId,
                exception = it,
            )
            retryRefreshOrSignOut(traceId, rcId)
        }
    }

    private fun retryRefreshOrSignOut(traceId: String?, rcId: String?) {
        if (numberOfFail.incrementAndGet() < MAX_RETRY_FAIL) {
            refreshTokenIfNeeded(traceId, rcId)
        } else {
            signOut()
        }
    }

    private fun reportRefreshTokenException(
        rcId: String?,
        traceId: String?,
        authException: AuthorizationException?,
    ) {
        kotlin.runCatching {
            reporter.reportException(
                NeedReLoggingException(
                    "Session expirée rcId : $rcId" +
                        " traceId : $traceId authException : $authException authState :" +
                        " ${authStateManager.currentState.jsonSerializeString()}",
                ),
            )
        }
    }

    private fun reportRefreshTokenUnexpectedException(
        rcId: String?,
        traceId: String?,
        exception: Throwable,
    ) =
        kotlin.runCatching {
            reporter.reportException(
                RefreshTokenUnexpectedException(
                    message = "Refresh token unexpected exception rcId : $rcId" +
                        " traceId : $traceId exception : ${exception.message}",
                    cause = exception,
                ),
            )
            Timber.e(exception, "Refresh token unexpected exception")
        }

    private fun AuthorizationException.toItmConnectException(): ItmConnectAuthorizationException {
        return when {
            // No network error
            type == NETWORK_ERROR_TYPE && code == NETWORK_ERROR_CODE -> ItmConnectAuthorizationException.NoNetwork
            // All 400X error
            type == TYPE_OAUTH_TOKEN_ERROR -> ItmConnectAuthorizationException.Fatal
            else -> ItmConnectAuthorizationException.Retryable
        }
    }

    private sealed class ItmConnectAuthorizationException {
        object NoNetwork : ItmConnectAuthorizationException()

        object Retryable : ItmConnectAuthorizationException()

        object Fatal : ItmConnectAuthorizationException()
    }
}
