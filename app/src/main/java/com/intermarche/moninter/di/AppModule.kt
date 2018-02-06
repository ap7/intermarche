package com.intermarche.moninter.di

import android.app.Application
import android.content.Context
import com.crashlytics.android.answers.Answers
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.intermarche.moninter.R
import com.intermarche.moninter.app.AndroidNetworkInfoSource
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.ItmUserSession
import com.intermarche.moninter.data.local.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.cart.PersistedShoppingCart
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.network.account.ItmConnectService
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.signin.DirectAccessSignInService
import com.intermarche.moninter.data.network.account.signin.SignInApi
import com.intermarche.moninter.data.network.account.signin.SignInService
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.NetworkCheckoutRepository
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.loyalty.NetworkLoyaltyRepository
import com.intermarche.moninter.data.network.product.search.NetworkProductSearchRepository
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfoSource
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ObservableShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.SyncedShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.system.ApplicationInfos
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationViewModel
import com.intermarche.moninter.ui.account.management.AccountAuthenticationViewModel
import com.intermarche.moninter.ui.account.management.AccountViewModel
import com.intermarche.moninter.ui.account.management.ItmConnectProvider
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.search.SearchViewModel
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.LocationProvider
import com.intermarche.moninter.ui.store.LocationSource
import com.intermarche.moninter.utils.connectivityManager
import dagger.Module
import dagger.Provides
import net.openid.appauth.AuthorizationService
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.OffsetDateTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.DateTimeFormatter.*
import org.threeten.bp.temporal.Temporal
import java.lang.reflect.Type
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Singleton


@Module
class AppModule(private val application: Application) {

    @Provides
    @Singleton
    fun provideContext(): Context = application

    @Provides
    @Singleton
    fun provideApplication(): Application = application

    /**
     * Provides a java.time capable Gson. This JSON parser can read and write ISO-8601 dateTimes, using standard formats
     * for Local Dates, Times and DateTimes, and using offset-only transport for ZonedDateTimes (because using zones is
     * not always supported on server-side)
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {

        class TemporalSerializer<T : Temporal>(private val formatter: DateTimeFormatter, private val parse: (String, DateTimeFormatter) -> T) :
                JsonSerializer<T>, JsonDeserializer<T> {
            override fun serialize(src: T?, typeOfSrc: Type?, context: JsonSerializationContext): JsonElement =
                    src?.let { JsonPrimitive(formatter.format(it)) } ?: JsonNull.INSTANCE

            override fun deserialize(json: JsonElement, typeOfT: Type?, context: JsonDeserializationContext): T =
                    json.asString!!.let { parse(it, formatter) }
        }

        return GsonBuilder()
                .registerTypeAdapter(ZonedDateTime::class.java, TemporalSerializer<ZonedDateTime>(ISO_OFFSET_DATE_TIME, ZonedDateTime::parse))
                .registerTypeAdapter(OffsetDateTime::class.java, TemporalSerializer<OffsetDateTime>(ISO_OFFSET_DATE_TIME, OffsetDateTime::parse))
                .registerTypeAdapter(LocalDateTime::class.java, TemporalSerializer<LocalDateTime>(ISO_LOCAL_DATE_TIME, LocalDateTime::parse))
                .registerTypeAdapter(LocalDate::class.java, TemporalSerializer<LocalDate>(ISO_LOCAL_DATE, LocalDate::parse))
                .registerTypeAdapter(LocalTime::class.java, TemporalSerializer<LocalTime>(ISO_LOCAL_TIME, LocalTime::parse))
                .create()
    }

    @Provides
    fun provideLocale(): Locale = Locale.getDefault()

    @Provides
    @Singleton
    fun provideRemoteLogger(): RemoteLogger = RemoteLogger(Answers.getInstance())

    @Provides
    @Singleton
    fun provideStringResource(context: Context): StringResource = StringResource(context)

    @Provides
    fun provideFormCountries(context: Context): List<Country> {
        return context.resources.getStringArray(R.array.country_code)
                .zip(context.resources.getStringArray(R.array.countries)) { code, label -> Country(code, label) }
    }

    @Provides
    fun provideFormGenders(context: Context): List<Gender> {
        return context.resources.getIntArray(R.array.genders_code)
                .zip(context.resources.getStringArray(R.array.genders_label)) { code, label -> Gender(code, label) }
    }

    @Provides
    fun provideNetworkInfoSource(context: Context): NetworkInfoSource {
        return AndroidNetworkInfoSource(context.connectivityManager)
    }

    @Provides
    @Singleton
    fun provideNetworkInfo(source: NetworkInfoSource): NetworkInfoStream = NetworkInfoStream(source)

    @Provides
    @Singleton
    fun provideApplicationInfos(context: Context): ApplicationInfos = ApplicationInfos(context)

    @Provides
    @Singleton
    fun provideShoppingCart(syncer: NetworkShoppingCartSyncer,
                            networkInfoStream: NetworkInfoStream,
                            db: MonInterDatabase): ShoppingCart {
        val memoryShoppingCart = MemoryShoppingCart(listOf())
        val persistedShoppingCart = PersistedShoppingCart(memoryShoppingCart, db.productDao(), db.shoppingCartItemDao(), Executors.newSingleThreadExecutor())
        val syncedShoppingCart = SyncedShoppingCart(persistedShoppingCart, networkInfoStream, syncer)
        return ObservableShoppingCart(syncedShoppingCart)
    }

    @Provides
    @Singleton
    fun provideShoppingCartSyncer(shoppingCartApi: ShoppingCartApi, eventRepository: ShoppingCartEventRepository): NetworkShoppingCartSyncer {
        return NetworkShoppingCartSyncer(shoppingCartApi, eventRepository, Executors.newSingleThreadExecutor())
    }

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
    fun provideLocalPreferences(preferencesStorage: PreferencesStorage, gson: Gson): LocalPreferences {
        return IntermarcheLocalPreferences(preferencesStorage, gson)
    }

    @Provides
    @Singleton
    fun provideOnlinePreferences(preferencesStorage: PreferencesStorage, gson: Gson): OnlinePreferences {
        return IntermarcheOnlinePreferences(preferencesStorage, gson)
    }

    @Provides
    @Singleton
    fun provideUserProfile(localPreferences: LocalPreferences, onlinePreferences: OnlinePreferences): UserProfile {
        return IntermarcheUserProfile(localPreferences, onlinePreferences)
    }

    @Provides
    fun provideAccountService(accountApi: AccountApi, onlinePreferences: OnlinePreferences, genders: List<Gender>, countries: List<Country>, gson: Gson, locale: Locale): AccountService {
        return NetworkAccountService(accountApi, onlinePreferences, genders, countries, gson, locale)
    }

    @Provides
    fun provideProductRepository(productSearchApi: ProductSearchApi): ProductSearchRepository {
        return NetworkProductSearchRepository(productSearchApi)
    }

    @Provides
    fun provideCheckoutRepository(checkoutApi: CheckoutApi, cartSyncer: NetworkShoppingCartSyncer): CheckoutRepository {
        return NetworkCheckoutRepository(checkoutApi, cartSyncer)
    }

    @Provides
    fun provideSearchViewModel(networkInfoStream: NetworkInfoStream,
                               productSearchRepository: ProductSearchRepository,
                               shoppingCart: ShoppingCart,
                               localPreferences: LocalPreferences,
                               locale: Locale): SearchViewModel {
        return SearchViewModel(networkInfoStream, productSearchRepository, shoppingCart, localPreferences, locale)
    }

    @Provides
    fun provideShoppingCartViewModel(shoppingCart: ShoppingCart, shoppingCartSyncer: NetworkShoppingCartSyncer, checkoutRepository: CheckoutRepository,
                                     userProfile: UserProfile, locale: Locale): ShoppingCartViewModel {
        return ShoppingCartViewModel(shoppingCart = shoppingCart, shoppingCartSyncer = shoppingCartSyncer,
                                     checkoutRepository = checkoutRepository,
                                     userProfile = userProfile,
                                     locale = locale)
    }

    @Provides
    fun provideHomeViewModel(shoppingCart: ShoppingCart,
                             locale: Locale,
                             localPreferences: LocalPreferences,
                             prospectusRepository: ProspectusRepository,
                             stringResource: StringResource): HomeViewModel {
        return HomeViewModel(shoppingCart, locale, localPreferences, prospectusRepository, stringResource)
    }

    @Provides
    fun provideAccountViewModel(userSession: UserSession, userProfile: UserProfile, localPreferences: LocalPreferences): AccountViewModel {
        return AccountViewModel(userSession, userProfile, localPreferences)
    }

    @Provides
    fun provideUserSession(signInService: SignInService,
                           onlinePreferences: OnlinePreferences,
                           syncer: NetworkShoppingCartSyncer,
                           shoppingCart: ShoppingCart): UserSession {
        return ItmUserSession(signInService = signInService,
                              onlinePreferences = onlinePreferences,
                              syncer = syncer,
                              shoppingCart = shoppingCart)
    }

    @Provides
    fun provideSignInService(onlinePreferences: OnlinePreferences,
                             gson: Gson,
                             signInApi: SignInApi,
                             accountService: AccountService,
                             storeApi: StoreApi,
                             userProfile: UserProfile): SignInService {

        return DirectAccessSignInService(signInApi = signInApi,
                                         accountService = accountService,
                                         storeApi = storeApi,
                                         onlinePreferences = onlinePreferences,
                                         userProfile = userProfile,
                                         gson = gson)
    }

    @Provides
    fun provideItmConnectService(onlinePreferences: OnlinePreferences,
                                 gson: Gson,
                                 accountService: AccountService,
                                 storeApi: StoreApi,
                                 authStateManager: AuthStateManager,
                                 userProfile: UserProfile): ItmConnectService {

        return ItmConnectService(accountService = accountService,
                                 storeApi = storeApi,
                                 onlinePreferences = onlinePreferences,
                                 userProfile = userProfile,
                                 authStateManager = authStateManager,
                                 gson = gson)
    }


    @Provides
    fun provideUniversesViewModel(productCategoryRepository: ProductCategoryRepository,
                                  localPreferences: LocalPreferences,
                                  shoppingCart: ShoppingCart,
                                  locale: Locale): ProductUniversesViewModel {
        return ProductUniversesViewModel(productCategoryRepository, localPreferences, shoppingCart, locale)
    }

    @Provides
    fun provideProductCategoryRefreshStrategy(repository: ProductCategoryRepository,
                                              localPreferences: LocalPreferences): ProductCategoryRefreshStrategy {
        return ProductCategoryRefreshStrategy(repository, localPreferences)
    }

    @Provides
    fun provideProductShelvesViewModel(productCategoryRepository: ProductCategoryRepository,
                                       shoppingCart: ShoppingCart,
                                       locale: Locale): ProductShelvesViewModel {
        return ProductShelvesViewModel(productCategoryRepository, shoppingCart, locale)
    }

    @Provides
    fun provideProductFamiliesViewModel(productCategoryRepository: ProductCategoryRepository,
                                        shoppingCart: ShoppingCart,
                                        locale: Locale): ProductFamiliesViewModel {
        return ProductFamiliesViewModel(productCategoryRepository, shoppingCart, locale)
    }

    @Provides
    @Singleton
    fun provideLoyaltyRepository(loyaltyApi: LoyaltyApi,
                                 gson: Gson,
                                 accountService: AccountService,
                                 onlinePreferences: OnlinePreferences): LoyaltyRepository {
        return NetworkLoyaltyRepository(loyaltyApi, gson, accountService, onlinePreferences)
    }

    @Provides
    fun provideFamilyProductListViewModel(productSearchRepository: ProductSearchRepository,
                                          shoppingCart: ShoppingCart,
                                          localPreferences: LocalPreferences,
                                          locale: Locale): ProductListViewModel {
        return ProductListViewModel(productSearchRepository, shoppingCart, localPreferences, locale)
    }

    @Singleton
    @Provides
    fun provideAuthStateManager(preferencesStorage: PreferencesStorage): AuthStateManager {
        return AuthStateManager(preferencesStorage)
    }

    @Singleton
    @Provides
    fun provideAuthorizationService(context: Context): AuthorizationService {
        return AuthorizationService(context)
    }

    @Provides
    fun provideItmConnectProvider(authStateManager: AuthStateManager, authorizationService: AuthorizationService, itmConnectService: ItmConnectService) =
            ItmConnectProvider(authStateManager, authorizationService, itmConnectService)

    @Provides
    fun provideAccountAuthenticationViewModel(localPreferences: LocalPreferences): AccountAuthenticationViewModel {
        return AccountAuthenticationViewModel(localPreferences)
    }

    @Provides
    fun provideLoyaltyAuthenticationViewModel(localPreferences: LocalPreferences): LoyaltyAuthenticationViewModel {
        return LoyaltyAuthenticationViewModel(localPreferences)
    }

    @Provides
    fun provideSplashViewModel(repository: AppVersioningRepository,
                               applicationInfos: ApplicationInfos,
                               localPreferences: LocalPreferences,
                               userSession: UserSession,
                               remoteLogger: RemoteLogger): SplashViewModel {
        return SplashViewModel(repository, applicationInfos, localPreferences, userSession, remoteLogger)
    }
}
