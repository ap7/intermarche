package com.intermarche.moninter

import android.app.Application
import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.IntermarcheLocalPreferences
import com.intermarche.moninter.data.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.IntermarcheUserProfilePreferences
import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.data.PreferencesStorage
import com.intermarche.moninter.data.UserProfilePreferences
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

    /*@Provides
    @Singleton
    fun provideLocale(): Locale = Locale.getDefault()

    @Provides
    @Singleton
    fun provideFusedLocation(context: Context): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideLocationProvider(context: Context, fusedLocationProviderClient: FusedLocationProviderClient): LocationProvider = AndroidLocationProvider(fusedLocationProviderClient)

    @Provides
    @Singleton
    fun provideLocationSource(context: Context, locationProvider: LocationProvider): LocationSource = AndroidLocationSource(context, locationProvider)

    @Provides
    @Singleton
    fun provideGeoDataApi(): GeoDataApi = Places.GeoDataApi

    @Provides
    @Singleton
    fun provideGoogleApiClient(context: Context): GoogleApiClient {
        return GoogleApiClient.Builder(context)
                .addApi(Places.GEO_DATA_API)
                .build()
    }

    @Provides
    @Singleton
    fun provideGeoCoder(context: Context, locale: Locale): Geocoder = Geocoder(context, locale)

    @Provides
    @Singleton
    fun providePlaceSearch(geoDataApi: GeoDataApi, googleApiClient: GoogleApiClient, geocoder: Geocoder): PlaceSearch {
        return GooglePlaceSearch(geoDataApi = geoDataApi, googleApiClient = googleApiClient, geocoder = geocoder)
    }

       @Provides
    fun provideStoreRepository(): StoreRepository {
        return NetworkStoreRepository(HttpApiFactory(BuildConfig.STORE_API_BASE_URL).createHttpAPi())
    }

    @Provides
    fun provideStoreLocatorViewModel(locationSource: LocationSource,
                                     placeSearch: PlaceSearch,
                                     storeRepository: StoreRepository,
                                     userPreferences: UserProfilePreferences,
                                     locale: Locale): StoreLocatorViewModel {
        return StoreLocatorViewModel(locationSource, placeSearch, storeRepository, userPreferences, locale)
    }*/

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
            UserProfilePreferences {
        return IntermarcheUserProfilePreferences(localPreferences, onlinePreferences)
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
    fun provideSignInViewModel(signInService: SignInService): SignInViewModel {
        return SignInViewModel(signInService)
    }
}