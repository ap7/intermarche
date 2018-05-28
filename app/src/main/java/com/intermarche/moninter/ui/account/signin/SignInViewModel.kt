package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.core.StoreUpdatesTracker
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import io.reactivex.Single

class SignInViewModel(private val userSession: UserSession,
                      private val userProfile: UserProfile,
                      private val appLifecycleSyncer: AppLifecycleSyncer,
                      private val storeUpdatesTracker: StoreUpdatesTracker) {


    fun signIn(email: String, password: String): Single<Boolean> {
        return userSession.signIn(email, password)
                .doOnComplete { appLifecycleSyncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn()) }
                .andThen(storeUpdatesTracker.observeUpdatesSubject().firstOrError())
    }

    fun shouldShowOnboarding() = userProfile.shouldShowOnboarding()
}