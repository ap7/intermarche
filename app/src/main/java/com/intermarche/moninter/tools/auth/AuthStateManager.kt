package com.intermarche.moninter.tools.auth

import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.auth.AuthServiceConfiguration
import com.intermarche.moninter.domain.auth.AuthStateRepository
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.RegistrationResponse
import net.openid.appauth.TokenResponse
import org.json.JSONObject
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference


class AuthStateManager(private val preferencesStorage: PreferencesStorage): AuthStateRepository {

    private var currentAuthState: AtomicReference<AuthState> = AtomicReference()
    val currentState: AuthState
        get() {
            return currentAuthState.get() ?: readState().also { currentAuthState.set(it) }
        }

    private var stateObservable = BehaviorSubject.create<AuthState>()

    override fun isAuthorized(): Observable<Boolean> = stateObservable.map { it.isAuthorized() }


    override fun updateServiceConfig(authServiceConfiguration: AuthServiceConfiguration) {
        authServiceConfiguration.endSessionEndPoint?.let { saveEndSessionUrl(it) }
        // We change the config in the current state, to hide this change for the user.
        // Config may be present in different places in the stored data.
        val currentStateJSON = currentState.jsonSerialize()
        val configJSON = JSONObject(authServiceConfiguration.jsonValue)

        if (currentStateJSON.has("config")) {
            currentStateJSON.put("config", configJSON)
        }

        currentStateJSON.optJSONObject("lastAuthorizationResponse")
                ?.optJSONObject("request")
                ?.put("configuration", configJSON)

        currentStateJSON.optJSONObject("mLastTokenResponse")
                ?.optJSONObject("request")
                ?.put("configuration", configJSON)

        replace(AuthState.jsonDeserialize(currentStateJSON))
    }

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

    override fun askForAFreshToken() {
        currentState.needsTokenRefresh = true
    }

    override fun removeAuthState() {
        replace(AuthState())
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

    override fun getEndSessionUrl(): String? {
        synchronized(this) {
            return preferencesStorage.get(END_SESSION_URL)
        }
    }

    fun observeState(): Observable<AuthState> = stateObservable
}

private const val KEY_STATE = "state"
private const val END_SESSION_URL = "endSessionUrl"
private const val TAG = "AuthStateManager"
