package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import io.reactivex.Completable
import java.lang.IllegalStateException

class SignInViewModel(private val userSession: UserSession,
                      private val userProfile: UserProfile,
                      private val appLifecycleSyncer: AppLifecycleSyncer) {


    fun signIn(email: String, password: String): Completable {
        return Completable.error(IllegalStateException("This method is not supported anymore. Use ITM connect"))
    }

    fun shouldShowOnboarding() = userProfile.shouldShowOnboarding()
}