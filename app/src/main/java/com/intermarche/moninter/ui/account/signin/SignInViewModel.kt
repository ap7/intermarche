package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.core.UserSession
import com.intermarche.moninter.domain.BusEvent.SigninEvent
import com.intermarche.moninter.domain.RxBus
import io.reactivex.Completable

class SignInViewModel(private val userSession: UserSession,
                      private val eventBus: RxBus) {

    fun signIn(email: String, password: String): Completable {
        return userSession.signIn(email, password)
    }

    fun publishSignInEvent() {
        eventBus.publish(SigninEvent())
    }
}