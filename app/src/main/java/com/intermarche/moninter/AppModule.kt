package com.intermarche.moninter

import android.app.Application
import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService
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
    fun provideAccountService(gson: Gson): AccountService {
        return NetworkAccountService(HttpApiFactory(BuildConfig.ACCOUNT_API_BASE_URL).createHttpAPi(), gson)
    }

}