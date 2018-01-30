package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.PreferencesStorage
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.RegistrationResponse
import net.openid.appauth.TokenResponse
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference


class AuthStateManager(private val preferencesStorage: PreferencesStorage) {

    private var currentAuthState: AtomicReference<AuthState> = AtomicReference()

    val currentState: AuthState
        get() {
            if (currentAuthState.get() != null) {
                return currentAuthState.get()
            }

            val state = readState()
            return if (currentAuthState.compareAndSet(null, state)) {
                state!!
            } else {
                currentAuthState.get()
            }
        }

    init {

    }

    fun replace(state: AuthState): AuthState {
        writeState(state)
        currentAuthState.set(state)
        return state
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

    private fun readState(): AuthState? {
        return synchronized(this) {
            try {
                val authStateJson = preferencesStorage.get(KEY_STATE)
                authStateJson?.let {
                    AuthState.jsonDeserialize(authStateJson)
                }
            } catch (e: Exception) {
                Timber.w(TAG, "Failed to deserialize stored auth state - discarding")
                return AuthState()
            }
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
}

private const val STORE_NAME = "AuthState"
private const val KEY_STATE = "state"
private const val TAG = "AuthStateManager"
