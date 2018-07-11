package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import io.reactivex.Completable

class SignInViewModel(private val userSession: UserSession,
                      private val userProfile: UserProfile,
                      private val appLifecycleSyncer: AppLifecycleSyncer) {


    fun signIn(email: String, password: String): Completable {
        return userSession.signIn(email, password)
                .doOnComplete { appLifecycleSyncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn()) }
    }

    fun shouldShowOnboarding() = userProfile.shouldShowOnboarding()
}