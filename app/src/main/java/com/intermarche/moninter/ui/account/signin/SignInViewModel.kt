package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.ext.rx.safeSubscribe
import io.reactivex.Completable

class SignInViewModel(private val userSession: UserSession, localPreferences: LocalPreferences) {

    private var localStore = localPreferences.getDriveStore()
    var storeUpdated = false

    init {
        observeStore(localPreferences)
    }


    private fun observeStore(localPreferences: LocalPreferences) {
        localPreferences.observeStore()
                .safeSubscribe { store ->
                    storeUpdated = store != localStore
                }
    }

    fun signIn(email: String, password: String): Completable {
        return userSession.signIn(email, password)
    }
}