package com.intermarche.moninter.di

import com.intermarche.moninter.core.StoreUpdatesTracker
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import dagger.Module
import dagger.Provides

@Module
class SignInModule {

    @SignInScope
    @Provides
    fun provideSignInViewModel(userSession: UserSession,
                               userProfile: UserProfile,
                               storeUpdatesTracker: StoreUpdatesTracker,
                               appLifecycleSyncer: AppLifecycleSyncer): SignInViewModel {
        return SignInViewModel(userSession = userSession, userProfile = userProfile, appLifecycleSyncer = appLifecycleSyncer, storeUpdatesTracker = storeUpdatesTracker)
    }
}