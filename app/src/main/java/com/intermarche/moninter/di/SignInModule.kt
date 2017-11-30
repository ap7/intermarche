package com.intermarche.moninter.di

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.SignInService
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.ui.account.management.ItmConnectProvider
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import dagger.Module
import dagger.Provides

@Module
class SignInModule {

    @SignInScope
    @Provides
    fun provideSignInViewModel(userSession: UserSession): SignInViewModel = SignInViewModel(userSession = userSession)

    @SignInScope
    @Provides
    fun provideAccountAuthenticationViewModel(authStateManager: AuthStateManager, signInService: SignInService) =
            ItmConnectProvider(authStateManager, signInService)
}