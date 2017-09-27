package com.intermarche.moninter

import android.app.Application
import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.IntermarcheLocalPreferences
import com.intermarche.moninter.data.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.data.PreferencesStorage
import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService
import com.intermarche.moninter.network.account.NetworkSignInService
import com.intermarche.moninter.network.account.SignInService
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.LocationProvider
import com.intermarche.moninter.ui.store.LocationSource
import com.intermarche.moninter.ui.store.StoreDetailViewModel
import dagger.Module
import dagger.Provides
import java.util.Locale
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
    fun provideLocale(): Locale = Locale.getDefault()

    @Provides
    @Singleton
    fun provideFusedLocation(context: Context): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideLocationProvider(fusedLocationProviderClient: FusedLocationProviderClient): LocationProvider = AndroidLocationProvider(fusedLocationProviderClient)

    @Provides
    @Singleton
    fun provideLocationSource(context: Context, locationProvider: LocationProvider): LocationSource = AndroidLocationSource(context, locationProvider)

    @Provides
    @Singleton
    fun providePreferencesStorage(context: Context): PreferencesStorage {
        return AndroidSharedPreferencesStorage(context)
    }

    @Provides
    @Singleton
    fun provideLocalUserPreferences(preferencesStorage: PreferencesStorage, gson: Gson): LocalPreferences {
        return IntermarcheLocalPreferences(preferencesStorage, gson)
    }

    @Provides
    @Singleton
    fun provideOnlinePreferences(preferencesStorage: PreferencesStorage, gson: Gson): OnlinePreferences {
        return IntermarcheOnlinePreferences(preferencesStorage, gson)
    }

    @Provides
    @Singleton
    fun provideUserProfilePreferences(localPreferences: LocalPreferences, onlinePreferences: OnlinePreferences):
            UserProfile {
        return IntermarcheUserProfile(localPreferences, onlinePreferences)
    }

    @Provides
    fun provideAccountService(gson: Gson): AccountService {
        return NetworkAccountService(HttpApiFactory(BuildConfig.ACCOUNT_API_BASE_URL).createHttpAPi(), gson)
    }

    @Provides
    fun provideSignInService(userPreferences: OnlinePreferences, gson: Gson): SignInService {
        return NetworkSignInService(HttpApiFactory(BuildConfig.SIGNIN_API_BASE_URL).createHttpAPi(), userPreferences, gson)
    }

    @Provides
    fun provideStoreDetailViewModel(locationSource: LocationSource,
                                    userPreferences: UserProfile): StoreDetailViewModel {
        return StoreDetailViewModel(locationSource, userPreferences)
    }
}