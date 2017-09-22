package com.intermarche.moninter

import android.app.Application
import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.PreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService
import com.intermarche.moninter.network.account.NetworkSignInService
import com.intermarche.moninter.network.account.SignInService
import com.intermarche.moninter.ui.account.SignInViewModel
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class AppModule(private val application: Application) {

    @Provides
    @Singleton
    fun provideContext(): Context = application

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun providePreferencesStorage(context: Context): PreferencesStorage {
        return AndroidSharedPreferencesStorage(context)
    }

    @Provides
    @Singleton
    fun provideUserPreferences(preferencesStorage: PreferencesStorage, gson: Gson): UserPreferences {
        return UserPreferences(preferencesStorage, gson)
    }

    @Provides
    fun provideAccountService(gson: Gson): AccountService {
        return NetworkAccountService(HttpApiFactory(BuildConfig.ACCOUNT_API_BASE_URL).createHttpAPi(), gson)
    }

    @Provides
    fun provideSignInService(userPreferences: UserPreferences, gson: Gson): SignInService {
        return NetworkSignInService(HttpApiFactory(BuildConfig.SIGNIN_API_BASE_URL).createHttpAPi(), userPreferences, gson)
    }

    @Provides
    fun provideSignInViewModel(signInService: SignInService): SignInViewModel {
        return SignInViewModel(signInService)
    }
}