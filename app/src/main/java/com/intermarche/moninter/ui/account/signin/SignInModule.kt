package com.intermarche.moninter.ui.account.signin

import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.account.DirectAccessSignInService
import com.intermarche.moninter.network.account.SignInService
import dagger.Module
import dagger.Provides

@Module
class SignInModule {

    @SignInScope
    @Provides
    fun provideSignInViewModel(signInService: SignInService): SignInViewModel {
        return SignInViewModel(signInService)
    }

    @Provides
    fun provideSignInService(userPreferences: OnlinePreferences, gson: Gson): SignInService {
        return DirectAccessSignInService(HttpApiFactory(BuildConfig.SIGNIN_API_BASE_URL).createHttpAPi(), userPreferences, gson)
    }
}