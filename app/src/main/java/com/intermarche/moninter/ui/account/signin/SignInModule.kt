package com.intermarche.moninter.ui.account.signin

import com.intermarche.moninter.UserSession
import dagger.Module
import dagger.Provides

@Module
class SignInModule {

    @SignInScope
    @Provides
    fun provideSignInViewModel(userSession: UserSession): SignInViewModel {
        return SignInViewModel(userSession = userSession)
    }

}