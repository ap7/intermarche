package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.network.account.SignInService
import io.reactivex.Completable

class SignInViewModel(private val signInService: SignInService) {

    fun signIn(email: String, password: String): Completable {
        return signInService.signIn(email, password)
    }
}