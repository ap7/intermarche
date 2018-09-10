package com.intermarche.moninter.di

import android.app.Application
import android.content.Context
import com.crashlytics.android.answers.Answers
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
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
import com.intermarche.moninter.data.network.account.NetworkSyncAccountService
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.account.management.CouponApi
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.management.NetworkUserAddressesRepository
import com.intermarche.moninter.data.network.account.signin.DirectAccessSignInService
import com.intermarche.moninter.data.network.account.signin.LegacySignInService
import com.intermarche.moninter.data.network.account.signin.SignInApi
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.NetworkCheckoutRepository
import com.intermarche.moninter.data.network.coupon.NetworkCouponRepository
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
import com.intermarche.moninter.domain.account.SubmitSmsOptinAndPhoneInteractor
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.domain.account.UpdateUserBillingAddressInteractor
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ObservableShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.cart.SyncedShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.loyalty.voucher.SubmitUserVouchersInteractor
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.StoreNextTimeSlotInteractor
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.GetHomeShopsUseCase
import com.intermarche.moninter.domain.store.shop.GetProductsByCategoryUseCase
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.ApplicationInfos
import com.intermarche.moninter.tools.analytics.TagContext
import com.intermarche.moninter.tools.analytics.TagLooper
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.TagTasks
import com.intermarche.moninter.tools.analytics.atinternet.AtTagManager
import com.intermarche.moninter.tools.analytics.atinternet.AtTagSender
import com.intermarche.moninter.tools.analytics.batch.BatchTagManager
import com.intermarche.moninter.tools.analytics.batch.BatchTagSender
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModelFactory
import com.intermarche.moninter.ui.account.loyalty.voucher.UserVouchersViewModelFactory
import com.intermarche.moninter.ui.account.loyalty.voucher.VoucherDetailsViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountBetaQuestionsViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModelFactory
import com.intermarche.moninter.ui.account.management.AccountViewModel
import com.intermarche.moninter.ui.account.management.ItmConnectProvider
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressViewModelFactory
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressViewModelFactory
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModelFactory
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneViewModelFactory
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.checkout.auth.CheckoutAuthenticationViewModel
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModelFactory
import com.intermarche.moninter.ui.checkout.shipping.DeliveryShippingViewModelFactory
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressViewModelFactory
import com.intermarche.moninter.ui.favourite.UsualProductsViewModelFactory
import com.intermarche.moninter.ui.home.HomeViewModel
import com.intermarche.moninter.ui.onboarding.OnboardingViewModel
import com.intermarche.moninter.ui.order.OrderDetailViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModelFactory
import com.intermarche.moninter.ui.product.families.ProductFamiliesViewModel
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.product.shelves.ProductShelvesViewModel
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModelFactory
import com.intermarche.moninter.ui.search.SearchViewModel
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.store.AndroidLocationProvider
import com.intermarche.moninter.ui.store.AndroidLocationSource
import com.intermarche.moninter.ui.store.LocationProvider
import com.intermarche.moninter.ui.store.LocationSource
import com.intermarche.moninter.ui.store.StoreDetailViewModelFactory
import com.intermarche.moninter.ui.store.delivery.TimeSlotsViewModel
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordViewModelFactory
import com.intermarche.moninter.ui.store.shop.ShopViewModel
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogViewModelFactory
import com.intermarche.moninter.ui.substitution.SubstitutionViewModelFactory
import com.intermarche.moninter.utils.buildGson
import com.intermarche.moninter.utils.connectivityManager
import dagger.Module
import dagger.Provides
import net.openid.appauth.AppAuthConfiguration
import net.openid.appauth.AuthorizationService
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Named
import javax.inject.Singleton

const val TAG_DATE_FORMATTER = "TAG_DATE_FORMATTER"


@Module
class AppModule(private val application: Application) {

    @Provides
    @Singleton
    fun provideContext(): Context = application

    @Provides
    @Singleton
    fun provideApplication(): Application = application

    @Provides
    @Singleton
    fun provideGson(): Gson = buildGson()

    @Provides
    fun provideLocale(): Locale = Locale.getDefault()

    @Provides
    fun provideProdErrorReporter(): ExceptionReporter {
        return CrashlyticsExceptionReporter()
    }

    @Provides
    @Singleton
    fun provideRemoteLogger(): RemoteLogger = RemoteLogger(Answers.getInstance())

    @Provides
    @Singleton
    fun provideStringResource(context: Context): AndroidResources = AndroidResources(context)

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
                            db: MonInterDatabase,
                            userProfile: UserProfile,
                            lifecycleSyncer: AppLifecycleSyncer): ShoppingCart {
        val memoryShoppingCart = MemoryShoppingCart(listOf())
        val persistedShoppingCart = PersistedShoppingCart(memoryShoppingCart, db.productDao(), db.shoppingCartItemDao(), Executors.newSingleThreadExecutor())
        val syncedShoppingCart = SyncedShoppingCart(shoppingCart = persistedShoppingCart,
                                                    networkInfoStream = networkInfoStream,
                                                    syncer = syncer,
                                                    userProfile = userProfile,
                                                    lifecycleSyncer = lifecycleSyncer)
        return ObservableShoppingCart(syncedShoppingCart)
    }

    @Provides
    @Singleton
    fun provideShoppingCartSyncer(shoppingCartApi: ShoppingCartApi, eventRepository: ShoppingCartEventRepository): NetworkShoppingCartSyncer {
        return NetworkShoppingCartSyncer(shoppingCartApi, eventRepository, Executors.newSingleThreadExecutor())
    }

    @Provides
    fun provideAppLifecycleSyncer(appLifecycleSyncer: NetworkShoppingCartSyncer): AppLifecycleSyncer {
        return appLifecycleSyncer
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
    fun provideLocalPreferences(preferencesStorage: PreferencesStorage): LocalPreferences {
        return IntermarcheLocalPreferences(preferencesStorage)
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
    fun provideAccountService(accountApi: AccountApi, authStateManager: AuthStateManager, onlinePreferences: OnlinePreferences, genders: List<Gender>, countries: List<Country>, gson: Gson): AccountService {
        return NetworkAccountService(accountApi, authStateManager, onlinePreferences, genders, countries, gson)
    }

    @Provides
    fun provideCheckoutRepository(checkoutApi: CheckoutApi, cartSyncer: NetworkShoppingCartSyncer): CheckoutRepository {
        return NetworkCheckoutRepository(checkoutApi, cartSyncer)
    }

    @Provides
    @Singleton
    fun provideCouponRepository(couponApi: CouponApi): CouponRepository {
        return NetworkCouponRepository(couponApi)
    }

    @Provides
    @Singleton
    fun provideDeliveryShippingViewModelFactory(userAddressesRepository: UserAddressesRepository): DeliveryShippingViewModelFactory {
        return DeliveryShippingViewModelFactory(userAddressesRepository)
    }

    @Provides
    @Singleton
    fun provideUserAddressesRepository(accountApi: AccountApi, storeApi: StoreApi, geolocationApi: GeolocationApi, countries: List<Country>, onlinePreferences: OnlinePreferences): UserAddressesRepository {
        return NetworkUserAddressesRepository(accountApi, storeApi, geolocationApi, countries, onlinePreferences)
    }

    @Provides
    fun provideSearchViewModel(networkInfoStream: NetworkInfoStream,
                               productSearchRepository: ProductSearchRepository,
                               shoppingCart: ShoppingCart,
                               storesManager: UserStoresManager,
                               locale: Locale,
                               resources: AndroidResources,
                               exceptionReporter: ExceptionReporter): SearchViewModel {
        return SearchViewModel(networkInfoStream, productSearchRepository, shoppingCart, storesManager, locale, resources, exceptionReporter)
    }

    @Provides
    fun provideShoppingCartViewModel(shoppingCart: ShoppingCart,
                                     appLifeCycleSyncer: NetworkShoppingCartSyncer,
                                     checkoutRepository: CheckoutRepository,
                                     userProfile: UserProfile,
                                     userSession: UserSession,
                                     locale: Locale,
                                     storesManager: UserStoresManager,
                                     productCategoryRepository: ProductCategoryRepository,
                                     syncAccountInteractor: SyncAccountInteractor,
                                     androidResources: AndroidResources): ShoppingCartViewModel {
        return ShoppingCartViewModel(shoppingCart = shoppingCart,
                                     appLifecycleSyncer = appLifeCycleSyncer,
                                     checkoutRepository = checkoutRepository,
                                     userProfile = userProfile,
                                     userSession = userSession,
                                     syncAccountInteractor = syncAccountInteractor,
                                     locale = locale,
                                     productCategoryRepository = productCategoryRepository,
                                     androidResources = androidResources,
                                     userStoresManager = storesManager)
    }

    @Provides
    fun provideHomeViewModel(shoppingCart: ShoppingCart,
                             userProfile: UserProfile,
                             accountService: AccountService,
                             storesManager: UserStoresManager,
                             prospectusRepository: ProspectusRepository,
                             ordersPlacedRepository: OrdersPlacedRepository,
                             loyaltyRepository: LoyaltyRepository,
                             storeNextTimeSlotInteractor: StoreNextTimeSlotInteractor,
                             getHomeShopsUseCase: GetHomeShopsUseCase,
                             userSession: UserSession,
                             syncAccountInteractor: SyncAccountInteractor,
                             androidResources: AndroidResources): HomeViewModel {
        return HomeViewModel(shoppingCart = shoppingCart,
                             userProfile = userProfile,
                             accountService = accountService,
                             storesManager = storesManager,
                             prospectusRepository = prospectusRepository,
                             orderPlacedRepository = ordersPlacedRepository,
                             loyaltyRepository = loyaltyRepository,
                             storeNextTimeSlotInteractor = storeNextTimeSlotInteractor,
                             getHomeShopsUseCase = getHomeShopsUseCase,
                             userSession = userSession,
                             syncAccountInteractor = syncAccountInteractor,
                             androidResources = androidResources)
    }

    @Provides
    fun provideOrderDetailViewModel(userProfile: UserProfile,
                                    ordersPlacedRepository: OrdersPlacedRepository): OrderDetailViewModel {
        return OrderDetailViewModel(userProfile = userProfile,
                                    orderPlacedRepository = ordersPlacedRepository)
    }

    @Provides
    fun provideAccountViewModel(userSession: UserSession, storesManager: UserStoresManager, userProfile: UserProfile, appLifeCycleSyncer: AppLifecycleSyncer, itmConnectProvider: ItmConnectProvider, syncAccountInteractor: SyncAccountInteractor): AccountViewModel {
        return AccountViewModel(userSession, userProfile, storesManager, appLifeCycleSyncer, itmConnectProvider, syncAccountInteractor)
    }

    @Provides
    fun provideUserSession(signInService: LegacySignInService,
                           onlinePreferences: OnlinePreferences,
                           authStateManager: AuthStateManager,
                           shoppingCart: ShoppingCart): UserSession {
        return ItmUserSession(signInService = signInService,
                              onlinePreferences = onlinePreferences,
                              authStateManager = authStateManager,
                              shoppingCart = shoppingCart)
    }

    @Provides
    fun provideSignInService(onlinePreferences: OnlinePreferences,
                             gson: Gson,
                             signInApi: SignInApi,
                             accountService: AccountService): LegacySignInService {

        return DirectAccessSignInService(signInApi = signInApi,
                                         accountService = accountService,
                                         onlinePreferences = onlinePreferences,
                                         gson = gson)
    }

    @Provides
    fun provideItmConnectService(onlinePreferences: OnlinePreferences,
                                 gson: Gson,
                                 accountService: AccountService,
                                 authStateManager: AuthStateManager): SyncAccountService {

        return NetworkSyncAccountService(accountService = accountService,
                                         onlinePreferences = onlinePreferences,
                                         gson = gson,
                                         authStateManager = authStateManager)
    }


    @Provides
    fun provideUniversesViewModel(usecase: GetUniversesUseCase,
                                  storesManager: UserStoresManager,
                                  shoppingCart: ShoppingCart): ProductUniversesViewModel {
        return ProductUniversesViewModel(usecase, storesManager, shoppingCart)
    }

    @Provides
    fun provideProductCategoryRefreshStrategy(repository: ProductCategoryRepository,
                                              storesManager: UserStoresManager): ProductCategoryRefreshStrategy {
        return ProductCategoryRefreshStrategy(repository, storesManager)
    }

    @Provides
    fun provideProductShelvesViewModel(productCategoryRepository: ProductCategoryRepository,
                                       shoppingCart: ShoppingCart,
                                       storesManager: UserStoresManager): ProductShelvesViewModel {
        return ProductShelvesViewModel(productCategoryRepository, shoppingCart, storesManager)
    }

    @Provides
    fun provideProductFamiliesViewModel(productCategoryRepository: ProductCategoryRepository,
                                        shoppingCart: ShoppingCart,
                                        storesManager: UserStoresManager): ProductFamiliesViewModel {
        return ProductFamiliesViewModel(productCategoryRepository, shoppingCart, storesManager)
    }

    @Provides
    fun provideFamilyProductListViewModel(productSearchRepository: ProductSearchRepository,
                                          shoppingCart: ShoppingCart,
                                          locale: Locale,
                                          storesManager: UserStoresManager,
                                          resources: AndroidResources,
                                          exceptionReporter: ExceptionReporter): ProductListViewModel {
        return ProductListViewModel(productSearchRepository, shoppingCart, locale, storesManager, resources, exceptionReporter)
    }

    @Singleton
    @Provides
    fun provideAuthStateManager(preferencesStorage: PreferencesStorage): AuthStateManager {
        return AuthStateManager(preferencesStorage)
    }

    @Singleton
    @Provides
    fun provideAuthAppConfiguration(): AppAuthConfiguration {
        return AppAuthConfiguration.DEFAULT
    }

    @Singleton
    @Provides
    fun provideAuthorizationService(context: Context, authConfiguration: AppAuthConfiguration): AuthorizationService {
        return AuthorizationService(context, authConfiguration)
    }

    @Provides
    fun provideItmConnectProvider(authStateManager: AuthStateManager,
                                  authorizationService: AuthorizationService,
                                  syncAccountService: SyncAccountService,
                                  lifeCycleSyncer: AppLifecycleSyncer,
                                  urlEnvConfig: UrlEnvConfig): ItmConnectProvider {
        return ItmConnectProvider(authStateManager, authorizationService, syncAccountService, lifeCycleSyncer, urlEnvConfig)
    }

    @Provides
    fun provideSplashViewModel(repository: AppVersioningRepository,
                               applicationInfos: ApplicationInfos,
                               localStoreRepository: UserLocalStoreRepository,
                               userSession: UserSession,
                               remoteLogger: RemoteLogger): SplashViewModel {
        return SplashViewModel(
                repository = repository,
                userLocalStoreRepository = localStoreRepository,
                applicationInfos = applicationInfos,
                userSession = userSession,
                remoteLogger = remoteLogger
        )
    }

    @Provides
    fun provideTimeSlotsViewModel(storeRepository: StoreRepository, storesManager: UserStoresManager): TimeSlotsViewModel {
        return TimeSlotsViewModel(storeRepository, storesManager)
    }

    @Provides
    fun provideCheckoutAuthenticationViewModel(shoppingCart: ShoppingCart,
                                               storesManager: UserStoresManager,
                                               appLifeCycleSyncer: AppLifecycleSyncer): CheckoutAuthenticationViewModel {
        return CheckoutAuthenticationViewModel(shoppingCart, storesManager, appLifeCycleSyncer)
    }

    @Provides
    @Singleton
    fun provideDeliveryShippingAddressesViewModelFactory(userAddressesRepository: UserAddressesRepository, upsertShippingAddressInteractor: UpsertShippingAddressInteractor): SelectShippingAddressViewModelFactory {
        return SelectShippingAddressViewModelFactory(userAddressesRepository, upsertShippingAddressInteractor)
    }

    @Provides
    @Singleton
    fun provideEditShippingAddressViewModelFactory(countries: List<Country>, upsertShippingAddressInteractor: UpsertShippingAddressInteractor, userAddressesRepository: UserAddressesRepository): AccountEditShippingAddressViewModelFactory {
        return AccountEditShippingAddressViewModelFactory(countries, upsertShippingAddressInteractor, userAddressesRepository)
    }

    @Provides
    @Singleton
    fun provideEditBillingAddressViewModelFactory(countries: List<Country>, updateInteractor: UpdateUserBillingAddressInteractor): AccountEditBillingAddressViewModelFactory {
        return AccountEditBillingAddressViewModelFactory(countries, updateInteractor)
    }

    @Provides
    @Singleton
    fun provideStoreDetailViewModelSupplier(locationSource: LocationSource,
                                            storesManager: UserStoresManager,
                                            userProfile: UserProfile,
                                            syncAccountInteractor: SyncAccountInteractor,
                                            saveDriveStore: SaveUserDriveStoreInteractor,
                                            saveLoyaltyStore: SaveUserLoyaltyStoreInteractor): StoreDetailViewModelFactory {
        return StoreDetailViewModelFactory(locationSource, storesManager, userProfile, syncAccountInteractor, saveDriveStore, saveLoyaltyStore)
    }

    @Singleton
    @Provides
    fun provideTagContext(storesManager: UserStoresManager, onlinePreferences: OnlinePreferences, userSession: UserSession) =
            TagContext(storesManager, onlinePreferences, userSession)

    @Singleton
    @Provides
    @Named(TAG_DATE_FORMATTER)
    fun provideTagDateFormatter() = DateTimeFormatter.ISO_OFFSET_DATE_TIME

    @Singleton
    @Provides
    fun provideTagLooper() = TagLooper()

    @Provides
    @Singleton
    fun provideAtTagSender(): AtTagSender {
        return AtTagSender()
    }

    @Provides
    @Singleton
    fun provideATTagManager(atTagSender: AtTagSender, tagContext: TagContext) = AtTagManager(atTagSender, tagContext)

    @Provides
    @Singleton
    fun provideBatchTagSender(@Named(TAG_DATE_FORMATTER) dateFormatter: DateTimeFormatter, locationSource: LocationSource): BatchTagSender {
        return BatchTagSender(dateFormatter, locationSource)
    }

    @Provides
    @Singleton
    fun provideBatchTagManager(tagSender: BatchTagSender, tagContext: TagContext) = BatchTagManager(tagSender, tagContext)


    @Singleton
    @Provides
    fun provideTagManager(tagLooper: TagLooper, atTagManager: AtTagManager, batchTagManager: BatchTagManager) = TagManager(tagLooper, batchTagManager, atTagManager)

    @Provides
    fun provideAccountOrdersViewModelFactory(resources: AndroidResources, context: Context,
                                             ordersPlacedRepository: OrdersPlacedRepository,
                                             userProfile: UserProfile) =
            AccountOrdersViewModelFactory(resources, context, userProfile, ordersPlacedRepository)

    @Provides
    @Singleton
    fun provideFullFormOptins(context: Context): List<OptinValue> {
        return context.resources.getIntArray(R.array.optins_code)
                .zip(context.resources.getStringArray(R.array.optins_label)) { code, label -> OptinValue(code == 1, label) }
    }

    @Provides
    fun provideNotificationsViewModelFactory(updateOptInsUseCase: UpdateOptInsUseCase,
                                             userPreferences: OnlinePreferences,
                                             optInValues: List<OptinValue>): NotificationsViewModelFactory {
        return NotificationsViewModelFactory(updateOptInsUseCase, userPreferences, optInValues)
    }

    @Provides
    fun providePaymentViewModelFactory(userProfile: UserProfile,
                                       loyaltyRepository: LoyaltyRepository,
                                       discountCodeRepository: DiscountCodeRepository,
                                       couponInteractor: ComputeAvailableCouponsAmountInteractor,
                                       resources: AndroidResources): PaymentViewModelFactory {
        return PaymentViewModelFactory(userProfile, loyaltyRepository, discountCodeRepository, couponInteractor, resources)
    }

    @Provides
    fun provideUsualProductsViewModelFactory(resources: AndroidResources,
                                             context: Context,
                                             userProfile: UserProfile,
                                             userSession: UserSession,
                                             shoppingCart: ShoppingCart,
                                             storesManager: UserStoresManager,
                                             productCategoryRepository: ProductCategoryRepository,
                                             usualProductsRepository: ProductSearchRepository,
                                             productLocalPreferences: ProductLocalPreferences): UsualProductsViewModelFactory {
        return UsualProductsViewModelFactory(resources = resources,
                                             context = context,
                                             userProfile = userProfile,
                                             userSession = userSession,
                                             storesManager = storesManager,
                                             shoppingCart = shoppingCart,
                                             productCategoryRepository = productCategoryRepository,
                                             usualProductsRepository = usualProductsRepository,
                                             productLocalPreferences = productLocalPreferences)
    }

    @Provides
    fun provideSubstitutionViewModelFactory(resources: AndroidResources,
                                            shoppingCart: ShoppingCart,
                                            productCategoryRepository: ProductCategoryRepository,
                                            productLocalPreferences: ProductLocalPreferences): SubstitutionViewModelFactory {
        return SubstitutionViewModelFactory(resources = resources,
                                            shoppingCart = shoppingCart,
                                            productCategoryRepository = productCategoryRepository,
                                            productLocalPreferences = productLocalPreferences)
    }

    @Provides
    fun provideShopViewModel(getShopUseCase: GetShopUseCase,
                             shoppingCart: ShoppingCart,
                             storesManager: UserStoresManager): ShopViewModel {
        return ShopViewModel(getShopUseCase, shoppingCart, storesManager)
    }

    @Provides
    fun provideShopProductListViewModel(productsByCategoryUseCase: GetProductsByCategoryUseCase,
                                        shoppingCart: ShoppingCart,
                                        locale: Locale,
                                        resources: AndroidResources,
                                        exceptionReporter: ExceptionReporter): com.intermarche.moninter.ui.store.shop.ProductListViewModel {
        return com.intermarche.moninter.ui.store.shop.ProductListViewModel(productsByCategoryUseCase, shoppingCart, locale, resources, exceptionReporter)
    }

    @Provides
    fun provideLoyaltyViewModelFactory(loyaltyRepository: LoyaltyRepository, userProfile: UserProfile, accountService: AccountService, storeRepository: StoreRepository, getUserVouchersInteractor: GetUserVouchersInteractor): LoyaltyViewModelFactory {
        return LoyaltyViewModelFactory(loyaltyRepository, userProfile, accountService, storeRepository, getUserVouchersInteractor)
    }


    @Provides
    @Singleton
    fun provideRequestCellPhoneViewModelFactory(submitSmsOptinAndPhoneInteractor: SubmitSmsOptinAndPhoneInteractor): RequestCellPhoneViewModelFactory {
        return RequestCellPhoneViewModelFactory(submitSmsOptinAndPhoneInteractor)
    }

    @Provides
    @Singleton
    fun provideOnboardingViewModel(userProfile: UserProfile) = OnboardingViewModel(userProfile)

    @Provides
    @Singleton
    fun provideStorePasswordViewModelFactory(saveDriveStore: SaveUserDriveStoreInteractor, localPreferences: LocalPreferences, storeRepository: StoreRepository): PrivateStorePasswordViewModelFactory {
        return PrivateStorePasswordViewModelFactory(saveDriveStore, localPreferences, storeRepository)
    }

    @Provides
    @Singleton
    fun provideAccountBetaQuestionsViewModelFactory(context: Context, localPreferences: LocalPreferences) = AccountBetaQuestionsViewModelFactory(context, localPreferences)

    @Provides
    @Singleton
    fun provideProductDetailsViewModelFactory(storesManager: UserStoresManager, shoppingCart: ShoppingCart, productDetailsInteractor: GetProductDetailsInteractor): ProductDetailsViewModelFactory {
        return ProductDetailsViewModelFactory(storesManager, shoppingCart, productDetailsInteractor)
    }

    @Provides
    @Singleton
    fun provideChooseBetweenStoresDialogViewModelFactory(saveDriveStoreInteractor: SaveUserDriveStoreInteractor): ChooseBetweenStoresDialogViewModelFactory {
        return ChooseBetweenStoresDialogViewModelFactory(saveDriveStoreInteractor)
    }

    @Provides
    @Singleton
    fun provideProductSearchAutocompleteViewModelFactory(productSearchRepository: ProductSearchRepository, storesManager: UserStoresManager): ProductSearchAutocompleteViewModelFactory {
        return ProductSearchAutocompleteViewModelFactory(productSearchRepository, storesManager)
    }

    @Provides
    @Singleton
    fun provideTagTasks(storesManager: UserStoresManager, tagManager: TagManager): TagTasks {
        return TagTasks(storesManager, tagManager)
    }

    @Provides
    @Singleton
    fun provideVouchersViewModelFactory(getUserVouchersInteractor: GetUserVouchersInteractor, submitUserVouchersInteractor: SubmitUserVouchersInteractor): UserVouchersViewModelFactory {
        return UserVouchersViewModelFactory(getUserVouchersInteractor, submitUserVouchersInteractor)
    }

    @Provides
    @Singleton
    fun provideVoucherDetailsViewModelFactory(): VoucherDetailsViewModelFactory {
        return VoucherDetailsViewModelFactory()
    }
}
