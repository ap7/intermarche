package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.PreferencesStorage
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.RegistrationResponse
import net.openid.appauth.TokenResponse
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject


class AuthStateManager(private val preferencesStorage: PreferencesStorage) {

    private var currentAuthState: AtomicReference<AuthState> = AtomicReference()
    val currentState: AuthState
        get() {
            return currentAuthState.get() ?: readState().also { currentAuthState.set(it) }
        }

    private var stateObservable = BehaviorSubject.create<AuthState>()

    fun saveCurrent() {
        writeState(currentState)
        stateObservable.onNext(currentState)
    }

    fun replace(state: AuthState): AuthState {
        writeState(state)
        currentAuthState.set(state)
        stateObservable.onNext(state)
        return state
    }

    fun askForAFreshToken() {
        currentState.needsTokenRefresh = true
    }

    fun removeAuthState() {
        currentAuthState.set(null)
        stateObservable = BehaviorSubject.create<AuthState>()
        removeState()
    }

    fun updateAfterAuthorization(response: AuthorizationResponse?, ex: AuthorizationException?): AuthState {
        val current = currentState
        current.update(response, ex)
        return replace(current)
    }

    fun updateAfterTokenResponse(response: TokenResponse?, ex: AuthorizationException?): AuthState {
        val current = currentState
        current.update(response, ex)
        return replace(current)
    }

    fun updateAfterRegistration(response: RegistrationResponse, ex: AuthorizationException?): AuthState {
        val current = currentState
        if (ex != null) {
            return current
        }

        current.update(response)
        return replace(current)
    }

    private fun readState(): AuthState {
        return synchronized(this) {
            try {
                val authStateJson = preferencesStorage.get(KEY_STATE)
                authStateJson?.let { AuthState.jsonDeserialize(authStateJson) } ?: AuthState()
            } catch (e: Exception) {
                Timber.w(TAG, "Failed to deserialize stored auth state - discarding")
                return AuthState()
            }
        }
    }

    private fun removeState() {
        return synchronized(this) {
            preferencesStorage.remove(KEY_STATE)
        }
    }

    private fun writeState(state: AuthState) {
        synchronized(this) {
            preferencesStorage.save(KEY_STATE, state.jsonSerializeString())
        }
    }

    fun containsState(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(KEY_STATE)
        }
    }

    fun saveEndSessionUrl(url: String) {
        synchronized(this) {
            preferencesStorage.save(END_SESSION_URL, url)
        }
    }

    fun getEndSessionUrl(): String? {
        synchronized(this) {
            return preferencesStorage.get(END_SESSION_URL)
        }
    }

    fun observeState(): Observable<AuthState> = stateObservable
}

private const val KEY_STATE = "state"
private const val END_SESSION_URL = "endSessionUrl"
private const val TAG = "AuthStateManager"
