package com.intermarche.moninter.di

import com.intermarche.moninter.core.UserSession
import com.intermarche.moninter.domain.RxBus
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import dagger.Module
import dagger.Provides

@Module
class SignInModule {

    @SignInScope
    @Provides
    fun provideSignInViewModel(userSession: UserSession, eventBus: RxBus): SignInViewModel {
        return SignInViewModel(userSession = userSession, eventBus = eventBus)
    }
}