package com.intermarche.moninter.tools.auth

import com.intermarche.moninter.domain.SecuredSharedPref
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.END_SESSION_ENDPOINT
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.TokenResponse
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class AuthStateManager(
    private val securedSharedPref: SecuredSharedPref,
    private val exceptionReporter: ExceptionReporter,
    private val urlEnvConfig: UrlEnvConfig,
) : AuthStateRepository {

    companion object {
        private const val OLD_ITM_DOMAIN = "mousquetaires.com"
        const val AUTHSTATE_SHAREDPREF_KEY = "state"
    }

    private val lock = ReentrantLock()
    private var currentAuthState: AtomicReference<AuthState> = AtomicReference()
    val currentState: AuthState
        get() {
            lock.withLock {
                return currentAuthState.get() ?: readState().also { currentAuthState.set(it) }
            }
        }

    private var stateObservable = BehaviorSubject.create<AuthState>()

    override fun observesAuthorized(): Observable<Boolean> = lock.withLock {
        stateObservable.map { it.isAuthorized }
    }

    fun saveCurrent() {
        lock.withLock {
            writeState(currentState)
            stateObservable.onNext(currentState)
        }
    }

    fun replace(state: AuthState, writeSharedPref: Boolean = true): AuthState {
        lock.withLock {
            if (writeSharedPref) {
                writeState(state)
            }
            currentAuthState.set(state)
            stateObservable.onNext(state)
            return state
        }
    }

    override fun removeAuthState() {
        lock.withLock {
            replace(AuthState(), writeSharedPref = false)
            removeState()
        }
    }

    override fun isAuthorized(): Boolean {
        return currentState.isAuthorized
    }

    override fun getEndSessionUrl(): String {
        val baseUrl = if (FeatureFlippingConfig.isRealmCustomersEnabled()) {
            urlEnvConfig.itmConnectWithSocialLoginBaseUrl
        } else {
            urlEnvConfig.itmConnectBaseUrl
        }
        val idToken = currentState.idToken.takeUnless { it.isNullOrBlank() }
        val rootUrl = baseUrl + END_SESSION_ENDPOINT
        return idToken?.let {
            "$rootUrl?id_token_hint=$it"
        } ?: rootUrl
    }

    fun updateAfterAuthorization(
        response: AuthorizationResponse?,
        ex: AuthorizationException?,
    ): AuthState {
        lock.withLock {
            val current = currentState
            current.update(response, ex)
            return replace(current)
        }
    }

    fun updateAfterTokenResponse(response: TokenResponse?, ex: AuthorizationException?): AuthState {
        lock.withLock {
            val current = currentState
            current.update(response, ex)
            return replace(current)
        }
    }

    private fun readState(): AuthState {
        lock.withLock {
            val authStateJson = securedSharedPref.get(AUTHSTATE_SHAREDPREF_KEY)
            return try {
                authStateJson?.let {
                    AuthState.jsonDeserialize(authStateJson)
                }?.takeIf {
                    val isValid = isSavedStateValid(it)
                    if (!isValid) {
                        removeAuthState()
                    }
                    isValid
                } ?: AuthState()
            } catch (e: Exception) {
                Timber.w(TAG, "Failed to deserialize stored auth state - discarding")
                exceptionReporter.reportException(
                    AuthStateDeserializeNotFatalException(
                        "Failed to deserialize stored auth state : $authStateJson",
                    ),
                )
                AuthState()
            }
        }
    }

    private fun isSavedStateValid(lastSavedState: AuthState): Boolean {
        val lastConf: AuthorizationServiceConfiguration? =
            lastSavedState.authorizationServiceConfiguration
        return lastConf?.authorizationEndpoint.toString()
            .contains(OLD_ITM_DOMAIN, true).not()
    }

    private fun removeState() {
        lock.withLock {
            if (securedSharedPref.contains(END_SESSION_URL)) {
                securedSharedPref.remove(END_SESSION_URL)
            }
            return securedSharedPref.remove(AUTHSTATE_SHAREDPREF_KEY)
        }
    }

    private fun writeState(state: AuthState) {
        lock.withLock {
            securedSharedPref.save(AUTHSTATE_SHAREDPREF_KEY, state.jsonSerializeString())
        }
    }

    fun containsState(): Boolean {
        lock.withLock {
            return securedSharedPref.contains(AUTHSTATE_SHAREDPREF_KEY)
        }
    }

    fun observeState(): Observable<AuthState> = stateObservable
}

private const val END_SESSION_URL = "endSessionUrl"
private const val TAG = "AuthStateManager"

class AuthStateDeserializeNotFatalException(message: String) : Throwable(message = message)
