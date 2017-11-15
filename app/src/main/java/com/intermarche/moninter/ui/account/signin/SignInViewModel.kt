package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.domain.UserSession
import io.reactivex.Completable

class SignInViewModel(private val userSession: UserSession) {

    fun signIn(email: String, password: String): Completable {
        return userSession.signIn(email, password)
    }
}