package com.intermarche.moninter.di

import android.app.Application
import android.content.Context
import android.content.res.AssetManager
import androidx.room.Room
import com.batch.android.Batch
import com.batch.android.BatchInboxFetcher
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.PixieTagManager
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagLooper
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceActionSender
import com.intermarche.moninter.analytics.trackers.dynatrace.DynatraceTagManager
import com.intermarche.moninter.analytics.trackers.google.FireBaseTagManager
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.data.AppLifecycleRouter
import com.intermarche.moninter.data.DataProductCategoryRepository
import com.intermarche.moninter.data.ItmUserSession
import com.intermarche.moninter.data.ResetAppDataManagerImp
import com.intermarche.moninter.data.advertisement.LuckyCartApi
import com.intermarche.moninter.data.advertisement.LuckyCartGameApi
import com.intermarche.moninter.data.advertisement.LuckyCartRepositoryImpl
import com.intermarche.moninter.data.advertisement.luckycartevents.LuckyCartShopperEventsApi
import com.intermarche.moninter.data.advertisement.luckycartshopperexperience.LuckyCartShopperExperienceApi
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.cache.InMemoryCache
import com.intermarche.moninter.data.cache.LRUPersistentCache
import com.intermarche.moninter.data.cache.TTL
import com.intermarche.moninter.data.cart.LocalShoppingCartDao
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.cart.ProductToDatabaseEntityConverter
import com.intermarche.moninter.data.cart.ShoppingCartItemsDao
import com.intermarche.moninter.data.featureflipping.FeatureFlippingRepositoryImp
import com.intermarche.moninter.data.incidents.IncidentsRepositoryImp
import com.intermarche.moninter.data.local.MonInterDatabase
import com.intermarche.moninter.data.local.SharedPreferenceOnboardingRepository
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.local.bilanconso.ProductsByScoreDao
import com.intermarche.moninter.data.local.config.LocalConfigRepository
import com.intermarche.moninter.data.local.memo.MemoDao
import com.intermarche.moninter.data.local.memo.MemoDatabase
import com.intermarche.moninter.data.local.memo.UserMemoRepositoryImp
import com.intermarche.moninter.data.local.product.ProductLocalSharedPreferences
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.local.sqlite.Transaction
import com.intermarche.moninter.data.local.sqlite.provideSQLiteMigrations
import com.intermarche.moninter.data.local.sqlite.toRoomMigration
import com.intermarche.moninter.data.local.store.user.SharedPrefUserLocalStoreRepository
import com.intermarche.moninter.data.mkpsellerpinfo.MkpSellerInfoApi
import com.intermarche.moninter.data.mkpsellerpinfo.MkpSellerRepositoryImpl
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.AccountIdentityApi
import com.intermarche.moninter.data.network.account.activation.EmailActivationRepositoryImp
import com.intermarche.moninter.data.network.account.management.AccountIdentityRepositoryImpl
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.data.network.account.orders.TicketsApi
import com.intermarche.moninter.data.network.account.orders.TicketsRepositoryImpl
import com.intermarche.moninter.data.network.account.resetPassword.ResetPasswordRepositoryImp
import com.intermarche.moninter.data.network.account.sav.NetworkSavRepository
import com.intermarche.moninter.data.network.account.sav.NetworkSavService
import com.intermarche.moninter.data.network.account.sav.SavApi
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireDao
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireDataBase
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.account.util.GeolocationRepositoryImpl
import com.intermarche.moninter.data.network.bilanconso.BilanConsoApi
import com.intermarche.moninter.data.network.bilanconso.BilanConsoReportsRepositoryImp
import com.intermarche.moninter.data.network.bilanconso.BilanConsoSavingsRepositoryImp
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.data.network.cart.CartsSyncerJobsRepositoryImpl
import com.intermarche.moninter.data.network.cart.ServerCartsRepositoryImpl
import com.intermarche.moninter.data.network.checkout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.checkout.DeliveriesRepositoryImpl
import com.intermarche.moninter.data.network.checkout.OrderErrorMapper
import com.intermarche.moninter.data.network.checkout.ValidationErrorMapper
import com.intermarche.moninter.data.network.community.CommunityApi
import com.intermarche.moninter.data.network.community.CommunityFamilyRepositoryImpl
import com.intermarche.moninter.data.network.datalayer.DataLayerApi
import com.intermarche.moninter.data.network.datalayer.ImpDataLayerRepository
import com.intermarche.moninter.data.network.discount.DiscountCodeApi
import com.intermarche.moninter.data.network.discount.NetworkDiscountCodeRepository
import com.intermarche.moninter.data.network.dynamicui.DynamicUiRepositoryImp
import com.intermarche.moninter.data.network.favourite.FavouriteListsApi
import com.intermarche.moninter.data.network.favourite.NetworkFavouriteListsRepository
import com.intermarche.moninter.data.network.gasstation.GasStationApi
import com.intermarche.moninter.data.network.gasstation.GasStationRepositoryImp
import com.intermarche.moninter.data.network.home.RemoteHomeRowRepoImpl
import com.intermarche.moninter.data.network.home.TGTGRepositoryImpl
import com.intermarche.moninter.data.network.home.TGTGRepositoryImplLegacy
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.loyalty.NetworkLoyaltyRepository
import com.intermarche.moninter.data.network.loyalty.NetworkStickersOperationsRepository
import com.intermarche.moninter.data.network.loyalty.voucher.CatalinaEncrypter
import com.intermarche.moninter.data.network.loyalty.voucher.NetworkVoucherRepository
import com.intermarche.moninter.data.network.loyalty.voucher.UserVouchersStatus
import com.intermarche.moninter.data.network.loyalty.voucher.VoucherApi
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerOfferRepository
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerProductApi
import com.intermarche.moninter.data.network.notification.NotificationRepositoryImpl
import com.intermarche.moninter.data.network.offers.CustomOffersApi
import com.intermarche.moninter.data.network.offers.CustomOffersRepositoryImpl
import com.intermarche.moninter.data.network.order.NetworkOrdersPlacedRepository
import com.intermarche.moninter.data.network.order.OrdersPlacedApi
import com.intermarche.moninter.data.network.order.PagedOrderPlacedRepositoryImpl
import com.intermarche.moninter.data.network.order.marketplace.contact.MkpSellerContactApi
import com.intermarche.moninter.data.network.order.marketplace.contact.MkpSellerContactRepositoryImpl
import com.intermarche.moninter.data.network.order.marketplace.rating.MkpSellerRatingApi
import com.intermarche.moninter.data.network.order.marketplace.rating.MkpSellerRatingRepositoryImpl
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.category.NetworkProductCategoryRepository
import com.intermarche.moninter.data.network.product.category.ProductCategoryApi
import com.intermarche.moninter.data.network.product.category.RawProductCategories
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository
import com.intermarche.moninter.data.network.product.recommendation.RecommendationParamsRepositoryImp
import com.intermarche.moninter.data.network.product.recommendation.RecommendationRepositoryImp
import com.intermarche.moninter.data.network.product.scan.ScanHistoryRepositoryImp
import com.intermarche.moninter.data.network.product.search.NetworkProductSearchRepository
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.search.ProductsSearchResponseJson
import com.intermarche.moninter.data.network.product.shops.NetworkShopRepository
import com.intermarche.moninter.data.network.remoteParams.RemoteParamsRepositoryImp
import com.intermarche.moninter.data.network.remoteconfig.RemoteAssetsRepoImpl
import com.intermarche.moninter.data.network.remoteconfig.RemoteBannersRepositoryImpl
import com.intermarche.moninter.data.network.remoteconfig.RemoteOnboardingTemplatesImpl
import com.intermarche.moninter.data.network.remoteconfig.RemoteOrderStatusRepositoryImpl
import com.intermarche.moninter.data.network.remoteconfig.RemotePilotPdvRepoImpl
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationsApi
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationsNetworkRepository
import com.intermarche.moninter.data.network.store.NetworkStoreRepository
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.prospectus.NetworkProspectusRepository
import com.intermarche.moninter.data.network.store.prospectus.ProspectusITMApi
import com.intermarche.moninter.data.network.store.prospectus.ProspectusProductListResponseJson
import com.intermarche.moninter.data.network.versioning.AppVersioningApi
import com.intermarche.moninter.data.network.versioning.NetworkAppVersioningRepository
import com.intermarche.moninter.data.network.versionstatus.VersionStatusApi
import com.intermarche.moninter.data.network.versionstatus.VersionStatusRepoImpl
import com.intermarche.moninter.data.payment.PaymentApi
import com.intermarche.moninter.data.payment.PaymentRepositoryImpl
import com.intermarche.moninter.data.remoteActions.RemoteActionsRepositoryImp
import com.intermarche.moninter.data.remotedatabase.RemoteDataBaseContract
import com.intermarche.moninter.data.retailmedia.RetailMediaRepositoryImp
import com.intermarche.moninter.data.retailmedia.XanderApi
import com.intermarche.moninter.data.scan.ScanHistoryDao
import com.intermarche.moninter.data.scan.ScanInnitFeedbackRepositoryImp
import com.intermarche.moninter.data.search.LocalUserQueryRepository
import com.intermarche.moninter.data.search.SuggestionsConfigRepositoryImpl
import com.intermarche.moninter.data.search.UserQueryDao
import com.intermarche.moninter.data.tag.BatchTagSender
import com.intermarche.moninter.data.wording.WordingRepositoryImp
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.ResetAppDataManager
import com.intermarche.moninter.domain.SecuredSharedPref
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountIdentityRepository
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationRepository
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.ResetPasswordRepository
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.account.tickets.TicketsRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportsRepository
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavingsRepository
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.domain.cart.ServerCartsRepository
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.community.CommunityRepository
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.datalayer.FetchDataLayerUseCase
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.domain.dynamicui.DynamicUiRepository
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.favourite.memo.UserMemoRepository
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasStationRepository
import com.intermarche.moninter.domain.home.TGTGRepository
import com.intermarche.moninter.domain.incidents.IncidentsRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.domain.loyalty.voucher.VoucherRepository
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfoRepository
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.domain.offers.CustomOffersRepository
import com.intermarche.moninter.domain.onboarding.OnboardingRepository
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import com.intermarche.moninter.domain.order.marketplace.contact.MkpSellerContactRepository
import com.intermarche.moninter.domain.order.marketplace.rating.MkpSellerRatingRepository
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.product.scan.ScanHistoryRepository
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.recommendation.RecommendationParamsRepository
import com.intermarche.moninter.domain.recommendation.RecommendationRepository
import com.intermarche.moninter.domain.remoteActions.RemoteActionsRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.RemoteHomeRowRepo
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.RemoteOnboardingTemplatesRepo
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusRepository
import com.intermarche.moninter.domain.retailmedia.RetailMediaRepository
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavService
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.domain.search.SuggestionsConfigRepository
import com.intermarche.moninter.domain.search.UserLastSearchQueriesRepository
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperationsRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionRepository
import com.intermarche.moninter.domain.store.storeLocator.StoreSearchAddressRepository
import com.intermarche.moninter.domain.store.storeLocator.repository.DqePlaceSearchRepository
import com.intermarche.moninter.domain.store.storeLocator.repository.DqeSearchAddressSuggestionRepository
import com.intermarche.moninter.domain.store.storeLocator.repository.GooglePlaceSearchRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import com.intermarche.moninter.domain.wording.WordingCache
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.NetworkSyncAccountService
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.store.storeLocator.address.search.repository.GooglePlaceSearchAddressSuggestionRepository
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.jakewharton.disklrucache.DiskLruCache
import dagger.Module
import dagger.Provides
import java.io.File
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.GlobalScope
import okhttp3.OkHttpClient
import org.threeten.bp.Duration
import org.threeten.bp.temporal.ChronoUnit

@Suppress("ToManyFunctions")
@Module
class DataModule {

    companion object {
        const val PROSPECTUS_TTL: Long = 6
    }

    @Provides
    @Singleton
    fun provideLifecycleSyncer(): AppLifecycleSyncer = AppLifecycleRouter()

    @Provides
    @Singleton
    fun provideItmConnectService(
        onlinePreferences: OnlinePreferences,
        gson: Gson,
        accountService: AccountService,
        authStateManager: AuthStateManager,
        userCacheService: UserCacheService
    ): SyncAccountService {
        return NetworkSyncAccountService(
            accountService = accountService,
            onlinePreferences = onlinePreferences,
            gson = gson,
            authStateManager = authStateManager,
            userCacheService = userCacheService
        )
    }

    @Provides
    @Singleton
    fun provideGson(): Gson = buildGson()

    @Provides
    @Singleton
    fun provideUserSession(
        onlinePreferences: OnlinePreferences,
        authStateManager: AuthStateManager,
        newsletterOptionsStorage: LocalNewsletterOptionsStorage,
        shoppingCartSyncer: ShoppingCartSyncer,
        userCacheService: UserCacheService
    ): UserSession {
        return ItmUserSession(
            onlinePreferences,
            authStateManager,
            newsletterOptionsStorage,
            shoppingCartSyncer,
            userCacheService
        )
    }

    @Provides
    @Singleton
    fun provideDatabase(application: Application): MonInterDatabase {
        return Room.databaseBuilder(
            application,
            MonInterDatabase::class.java,
            "MonInterDatabase"
        )
            .addMigrations(*provideSQLiteMigrations().map { it.toRoomMigration() }.toTypedArray())
            .build()
    }

    @Provides
    @Singleton
    fun provideQuestionnaireDataBase(application: Application):
        SmartConsoPreferencesQuestionnaireDataBase {
        return Room.databaseBuilder(
            application,
            SmartConsoPreferencesQuestionnaireDataBase::class.java,
            "QuestionnaireDataBase"
        )
            .build()
    }

    @Provides
    @Singleton
    fun provideQuestionnaireDao(questionnaireDataBase: SmartConsoPreferencesQuestionnaireDataBase):
        SmartConsoPreferencesQuestionnaireDao {
        return questionnaireDataBase.questionnaireDab()
    }

    @Provides
    @Singleton
    fun provideDiskLruCache(application: Application): DiskLruCache {
        val pathName = application.cacheDir.path +
            "/repositories/${LocalEnvironmentSwitch.selectedEnvironment()}"
        return DiskLruCache.open(
            File(pathName),
            BuildConfig.VERSION_CODE,
            3,
            (1 * 1024 * 1024).toLong() // 1Mo maximum (for all persisted data)
        )
    }

    @Provides
    fun provideConfigRepository(db: MonInterDatabase): LocalConfigRepository {
        return LocalConfigRepository(db.configDao())
    }

    @Provides
    fun provideLocalProductCategoryRepository(
        db: MonInterDatabase,
        configRepository: LocalConfigRepository
    ): LocalProductCategoryRepository {
        return LocalProductCategoryRepository(
            Transaction(db),
            db.productCategoryDao(),
            configRepository
        )
    }

    @Provides
    @Singleton
    fun provideRawProductCategoriesCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<RawProductCategories> {
        return LRUPersistentCache(
            gson,
            RawProductCategories::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideNetworkProductCategoryRepository(
        categoryApi: ProductCategoryApi,
        cache: Cache<RawProductCategories>
    ): NetworkProductCategoryRepository {
        return NetworkProductCategoryRepository(categoryApi, cache)
    }

    @Provides
    @Singleton
    fun provideProductCategoryRepository(
        networkProductCategoryRepository: NetworkProductCategoryRepository,
        localProductCategoryRepository: LocalProductCategoryRepository
    ): ProductCategoryRepository {
        return DataProductCategoryRepository(
            networkProductCategoryRepository,
            localProductCategoryRepository
        )
    }

    @Provides
    @Singleton
    fun provideProductToDatabaseEntityConverter(gson: Gson): ProductToDatabaseEntityConverter {
        return ProductToDatabaseEntityConverter(gson)
    }

    @Provides
    @Singleton
    fun provideLocalShoppingCartRepository(
        localShoppingCartDao: LocalShoppingCartDao,
        converter: ProductToDatabaseEntityConverter,
        onlinePreferences: OnlinePreferences,
        exceptionReporter: ExceptionReporter
    ): ShoppingCartRepository {
        return LocalShoppingCartRepository(
            localShoppingCartDao,
            converter,
            isUserConnectedInit = onlinePreferences.containsAccount(),
            onlinePreferences = onlinePreferences,
            exceptionReporter = exceptionReporter
        )
    }

    @Provides
    @Singleton
    fun provideDeliveriesTimeSlotsRepository(
        checkoutTunnelApi: CheckoutTunnelApi,
        gson: Gson
    ): DeliveriesRepository {
        return DeliveriesRepositoryImpl(checkoutTunnelApi, gson)
    }

    @Provides
    @Singleton
    fun provideLocalShoppingCartDao(
        shoppingcartItemsDao: ShoppingCartItemsDao,
        context: Context
    ): LocalShoppingCartDao {
        return LocalShoppingCartDao(shoppingcartItemsDao, context)
    }

    @Provides
    @Singleton
    fun provideShoppingCartItemsDao(monInterDatabase: MonInterDatabase): ShoppingCartItemsDao {
        return monInterDatabase.shoppingCartItemsDao()
    }

    @Suppress("LongParameterList")
    @Provides
    @Singleton
    fun provideShoppingCartSyncer(
        cartRepository: ShoppingCartRepository,
        storesManager: UserStoresManager,
        cartApi: CartApi,
        networkInfoStream: NetworkInfoStream,
        onlinePreferences: OnlinePreferences,
        gson: Gson
    ): ShoppingCartSyncer {
        return NetworkShoppingCartSyncer(
            cartRepository,
            storesManager,
            cartApi,
            networkInfoStream,
            onlinePreferences,
            gson = gson
        )
    }

    @Provides
    @Singleton
    fun provideNetworkAppVersionRepository(api: AppVersioningApi): AppVersioningRepository {
        return NetworkAppVersioningRepository(api)
    }

    @Provides
    @Singleton
    fun provideHomeProspectusCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<HomeProspectus>> {
        return LRUPersistentCache(
            gson,
            Array<HomeProspectus>::class.java,
            diskLruCache,
            TTL.expiringAfter(Duration.of(PROSPECTUS_TTL, ChronoUnit.HOURS))
        )
    }

    @Provides
    @Singleton
    fun provideSavThemesCache(gson: Gson, diskLruCache: DiskLruCache): Cache<Array<SavTheme>> {
        return LRUPersistentCache(
            gson,
            Array<SavTheme>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideContactFormCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<ContactFormTheme>> {
        return LRUPersistentCache(
            gson,
            Array<ContactFormTheme>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideProspectusCache(gson: Gson, diskLruCache: DiskLruCache): Cache<Prospectus> {
        return LRUPersistentCache(
            gson,
            Prospectus::class.java,
            diskLruCache,
            TTL.expiringAfter(Duration.of(PROSPECTUS_TTL, ChronoUnit.HOURS))
        )
    }

    @Provides
    @Singleton
    fun provideProspectusProductListCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<ProspectusProductListResponseJson> {
        return LRUPersistentCache(
            gson,
            ProspectusProductListResponseJson::class.java,
            diskLruCache,
            TTL.expiringAfter(Duration.of(PROSPECTUS_TTL, ChronoUnit.HOURS))
        )
    }

    @Provides
    @Singleton
    fun provideNetworkProspectusRepository(
        apiWs: ProspectusITMApi,
        cacheHomeProspectus: Cache<Array<HomeProspectus>>,
        cacheProspectus: Cache<Prospectus>,
        cacheProducts: Cache<ProspectusProductListResponseJson>
    ): ProspectusRepository {
        return NetworkProspectusRepository(
            apiWs,
            cacheHomeProspectus,
            cacheProspectus,
            cacheProducts
        )
    }

    @Provides
    @Singleton
    fun provideStoreDetailsCache(gson: Gson, diskLruCache: DiskLruCache): Cache<Store> {
        return LRUPersistentCache(
            gson,
            Store::class.java,
            diskLruCache,
            TTL.expiringAfter(Duration.of(1, ChronoUnit.DAYS))
        )
    }

    @Provides
    @Singleton
    fun provideNextSlotsCache(): Cache<List<NextTimeSlot>> {
        return InMemoryCache(TTL.expiringOnNextHour())
    }

    @Provides
    @Singleton
    fun provideShoppingListCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<ShoppingListItem>> {
        return LRUPersistentCache(
            gson,
            Array<ShoppingListItem>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideStoreLocatorRepository(
        api: StoreApi,
        accountApi: AccountApi,
        storeDetailsCache: Cache<Store>,
        nextTimeslotsCache: Cache<List<NextTimeSlot>>,
        onlinePreferences: OnlinePreferences,
        itmInterceptor: ItmInterceptor
    ): StoreRepository {
        return NetworkStoreRepository(
            api,
            accountApi,
            storeDetailsCache,
            nextTimeslotsCache,
            onlinePreferences,
            itmInterceptor
        )
    }

    @Provides
    @Singleton
    fun provideOrdersPlacedRepository(api: OrdersPlacedApi): OrdersPlacedRepository {
        return NetworkOrdersPlacedRepository(api)
    }

    @Provides
    @Singleton
    fun providePagedOrderPlacedRepository(
        api: OrdersPlacedApi,
        gson: Gson
    ): PagedOrderPlacedRepository {
        return PagedOrderPlacedRepositoryImpl(api, gson, getStringI18N(R.string.days))
    }

    @Provides
    @Singleton
    fun provideBilanConsoSavingsRepository(api: BilanConsoApi): BilanConsoSavingsRepository {
        return BilanConsoSavingsRepositoryImp(api)
    }

    @Provides
    @Singleton
    fun provideBilanConsoReportsRepository(
        api: BilanConsoApi,
        dao: ProductsByScoreDao
    ): BilanConsoReportsRepository {
        return BilanConsoReportsRepositoryImp(api, dao)
    }

    @Provides
    @Singleton
    fun provideScanHistoryRepository(
        scanHistoryDao: ScanHistoryDao,
        productSearchApi: ProductSearchApi,
        scoreLevelsRepository: ScoreLevelsRepository
    ): ScanHistoryRepository {
        return ScanHistoryRepositoryImp(scanHistoryDao, productSearchApi, scoreLevelsRepository)
    }

    @Provides
    @Singleton
    fun provideScanInnitFeedbackRepository(preferencesStorage: LocalPreferences): ScanInnitFeedbackRepository {
        return ScanInnitFeedbackRepositoryImp(preferencesStorage)
    }

    @Provides
    fun provideProductRepository(
        productSearchApi: ProductSearchApi,
        cacheSearch: Cache<ProductsSearchResponseJson>,
        cacheUsualProduct: Cache<Array<ProductJson>>,
        scoreLevelsRepository: ScoreLevelsRepository
    ): ProductSearchRepository {
        return NetworkProductSearchRepository(
            productSearchApi,
            cacheSearch,
            cacheUsualProduct,
            scoreLevelsRepository
        )
    }

    @Provides
    @Singleton
    fun provideProductDetailsRepository(
        productSearchApi: ProductSearchApi,
        itmInterceptor: ItmInterceptor
    ): ProductDetailsRepository {
        return NetworkProductDetailsRepository(productSearchApi, itmInterceptor)
    }

    @Provides
    @Singleton
    fun provideHomeShopsCache(gson: Gson, diskLruCache: DiskLruCache): Cache<HomeShops> {
        return LRUPersistentCache(
            gson = gson,
            type = HomeShops::class.java,
            diskLruCache = diskLruCache,
            defaultTtl = TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideShopCache(gson: Gson, diskLruCache: DiskLruCache): Cache<Shop> {
        return LRUPersistentCache(
            gson = gson,
            type = Shop::class.java,
            diskLruCache = diskLruCache,
            defaultTtl = TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideGalleryCache(gson: Gson, diskLruCache: DiskLruCache): Cache<Gallery> {
        return LRUPersistentCache(
            gson = gson,
            type = Gallery::class.java,
            diskLruCache = diskLruCache,
            defaultTtl = TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideUsualProductCache(gson: Gson, application: Application): Cache<Array<ProductJson>> {
        val pathName = "${application.cacheDir.path}/" +
            "repositories/${LocalEnvironmentSwitch.selectedEnvironment()}/usual_products"
        return LRUPersistentCache(
            gson = gson,
            type = Array<ProductJson>::class.java,
            diskLruCache = DiskLruCache.open(
                File(pathName),
                BuildConfig.VERSION_CODE,
                3,
                (8 * 1024 * 1024).toLong() // 1Mo maximum (for all persisted data)
            ),
            defaultTtl = TTL.expiringTomorrow()

        )
    }

    @Provides
    @Singleton
    fun provideShopRepository(
        productApi: ProductSearchApi,
        homeShopsCache: Cache<HomeShops>,
        shopCache: Cache<Shop>,
        galleryCache: Cache<Gallery>,
        scoreLevelsRepository: ScoreLevelsRepository
    ): ShopRepository {
        return NetworkShopRepository(
            productApi,
            homeShopsCache,
            shopCache,
            galleryCache,
            scoreLevelsRepository
        )
    }

    @Provides
    @Singleton
    fun provideDataLayerRepository(dataLayerApi: DataLayerApi): DataLayerRepository {
        return ImpDataLayerRepository(dataLayerApi)
    }

    @Provides
    fun provideProductLocalPreferences(application: Application): ProductLocalPreferences {
        return ProductLocalSharedPreferences(application)
    }

    @Provides
    fun provideDiscountCodeRepository(discountCodeApi: DiscountCodeApi): DiscountCodeRepository {
        return NetworkDiscountCodeRepository(discountCodeApi)
    }

    @Provides
    fun provideFavouriteListsRepository(
        favouriteListsApi: FavouriteListsApi,
        onlinePreferences: OnlinePreferences,
        userStoresManager: UserStoresManager,
        cache: Cache<Array<ShoppingListItem>>,
        gson: Gson,
        scoreLevelsRepository: ScoreLevelsRepository
    ): FavouriteListsRepository {
        return NetworkFavouriteListsRepository(
            favouriteListsApi,
            onlinePreferences,
            userStoresManager,
            cache = cache,
            gson = gson,
            scoreLevelsRepository = scoreLevelsRepository
        )
    }

    @Provides
    @Singleton
    fun provideUserLocalStoreRepository(
        application: Application,
        gson: Gson
    ): UserLocalStoreRepository {
        return SharedPrefUserLocalStoreRepository(application, gson)
    }

    @Provides
    @Singleton
    fun provideLoyaltyCache(gson: Gson, diskLruCache: DiskLruCache): Cache<LoyaltyState> {
        return LRUPersistentCache(
            gson = gson,
            type = LoyaltyState::class.java,
            diskLruCache = diskLruCache,
            defaultTtl = TTL.expiringAfter(Duration.of(1, ChronoUnit.DAYS)),
            shouldExpire = false
        )
    }

    @Provides
    fun provideLoyaltyRepository(
        loyaltyApi: LoyaltyApi,
        onlinePreferences: OnlinePreferences,
        gson: Gson,
        cache: Cache<LoyaltyState>,
        localPreferences: LocalPreferences
    ): LoyaltyRepository {
        return NetworkLoyaltyRepository(
            loyaltyApi, onlinePreferences, gson, cache, localPreferences
        )
    }

    @Provides
    @Singleton
    fun provideVoucherCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<DownloadableVoucher>> {
        return LRUPersistentCache(
            gson,
            Array<DownloadableVoucher>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideVoucherStatusCache(): Cache<UserVouchersStatus> {
        return InMemoryCache(TTL.expiringTomorrow())
    }

    @Provides
    @Singleton
    fun provideVoucherFiltersCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<VoucherFilter>> {
        return LRUPersistentCache(
            gson,
            Array<VoucherFilter>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    @Singleton
    fun provideProductsSearchResponseJson(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<ProductsSearchResponseJson> {
        return LRUPersistentCache(
            gson,
            ProductsSearchResponseJson::class.java,
            diskLruCache,
            TTL.expiringAfter(Duration.of(30, ChronoUnit.MINUTES))
        )
    }

    @Provides
    @Singleton
    fun provideCatalinaEncrypter(urlEnvConfig: UrlEnvConfig): CatalinaEncrypter {
        return CatalinaEncrypter(urlEnvConfig.catalinaKey)
    }

    @Provides
    @Singleton
    fun provideVoucherRepository(
        voucherApi: VoucherApi,
        voucherCache: Cache<Array<DownloadableVoucher>>,
        voucherStatusCache: Cache<UserVouchersStatus>,
        voucherBrandsCache: Cache<Array<VoucherFilter>>,
        catalinaEncrypter: CatalinaEncrypter
    ): VoucherRepository {
        return NetworkVoucherRepository(
            voucherApi = voucherApi,
            voucherCache = voucherCache,
            voucherStatusCache = voucherStatusCache,
            voucherFiltersCache = voucherBrandsCache,
            catalinaEncrypter = catalinaEncrypter
        )
    }

    @Provides
    @Singleton
    fun provideSavRepository(
        savApi: SavApi,
        cache: Cache<Array<SavTheme>>,
        contactFormCache: Cache<Array<ContactFormTheme>>
    ): SavRepository {
        return NetworkSavRepository(savApi, cache, contactFormCache)
    }

    @Provides
    @Singleton
    fun provideSavService(
        savRepository: SavRepository,
        onlinePreferences: OnlinePreferences
    ): SavService {
        return NetworkSavService(savRepository, onlinePreferences)
    }

    @Provides
    @Singleton
    fun provideNewsletterLocalStorage(application: Application): LocalNewsletterOptionsStorage {
        return LocalNewsletterOptionsStorage(application)
    }

    @Provides
    @Singleton
    fun provideShopAnimationsNetworkRepository(
        shopAnimationApi: ShopAnimationsApi,
        cacheHomeAnimations: Cache<Array<ShopAnimation>>
    ): ShopAnimationsRepository {
        return ShopAnimationsNetworkRepository(shopAnimationApi, cacheHomeAnimations)
    }

    @Provides
    @Singleton
    fun provideHomeAnimationsCache(
        gson: Gson,
        diskLruCache: DiskLruCache
    ): Cache<Array<ShopAnimation>> {
        return LRUPersistentCache(
            gson,
            Array<ShopAnimation>::class.java,
            diskLruCache,
            TTL.expiringTomorrow()
        )
    }

    @Provides
    fun provideEmailActivationRepository(accountApi: AccountApi): EmailActivationRepository {
        return EmailActivationRepositoryImp(accountApi)
    }

    @Provides
    fun provideAccountIdentityRepository(accountIdentityApi: AccountIdentityApi): AccountIdentityRepository {
        return AccountIdentityRepositoryImpl(accountIdentityApi)
    }

    @Provides
    fun provideCustomOffersRepository(api: CustomOffersApi): CustomOffersRepository {
        return CustomOffersRepositoryImpl(api)
    }

    @Provides
    fun provideCommunityRepository(api: CommunityApi): CommunityRepository {
        return CommunityFamilyRepositoryImpl(api)
    }

    @Provides
    fun provideTicketsRepository(api: TicketsApi): TicketsRepository {
        return TicketsRepositoryImpl(api)
    }

    /* ****************************************
     * Analytics
     * ****************************************/
    @Singleton
    @Provides
    fun provideTagContext(
        productCategoryRepository: ProductCategoryRepository,
        shoppingCartRepository: ShoppingCartRepository,
        onlinePreferences: OnlinePreferences,
        batchTagSender: BatchTagSender,
        userStoresManager: UserStoresManager,
        fetchDataLayerUseCase: FetchDataLayerUseCase
    ) =
        TagContext(
            productCategoryRepository = productCategoryRepository,
            shoppingCartRepository = shoppingCartRepository,
            fetchDataLayerUseCase = fetchDataLayerUseCase,
            onlinePreferences = onlinePreferences,
            batchTagSender = batchTagSender,
            userStoresManager = userStoresManager
        )

    @Singleton
    @Provides
    fun provideTagLooper() = TagLooper()

    @Provides
    @Singleton
    fun provideAdjustTagManager(
        onlinePreferences: OnlinePreferences,
        context: Context
    ): AdjustTagManager {
        return AdjustTagManager(
            onlinePreferences,
            BuildConfig.DEBUG,
            context = context
        )
    }

    @Provides
    @Singleton
    fun provideBatchTagSender(mobileNotificationsManager: MobileNotificationsManager):
        BatchTagSender {
        return BatchTagSender(mobileNotificationsManager.isSystemNotificationEnabled())
    }

    @Provides
    @Singleton
    fun provideBatchTagManager(tagSender: BatchTagSender) = BatchTagManager(tagSender)

    @Provides
    @Singleton
    fun provideDynatraceActionSender(): DynatraceActionSender {
        return DynatraceActionSender()
    }

    @Provides
    @Singleton
    fun provideFireBaseTagManager(
        firebaseAnalytics: FirebaseAnalytics,
        dmpTagUseCase: DmpTagUseCase,
        context: Context
    ): FireBaseTagManager {
        return FireBaseTagManager(firebaseAnalytics, dmpTagUseCase, context)
    }

    @Provides
    @Singleton
    fun provideScanHistoryDao(context: Context): ScanHistoryDao {
        return ScanHistoryDao(context)
    }

    @Provides
    @Singleton
    fun provideProductsByScoreDao(context: Context): ProductsByScoreDao {
        return ProductsByScoreDao(context)
    }

    @Provides
    @Singleton
    fun provideDynatraceTagManager(actionSender: DynatraceActionSender) =
        DynatraceTagManager(actionSender)

    @Provides
    @Singleton
    fun provideContentSquareTagManager() = ContentSquareTagManager()

    @Suppress("LongParameterList")
    @Singleton
    @Provides
    fun provideTagManager(
        tagLooper: TagLooper,
        batchTagManager: BatchTagManager,
        dynatraceTagManager: DynatraceTagManager,
        adjustTagManager: AdjustTagManager,
        contentSquareTagManager: ContentSquareTagManager,
        fireBaseTagManager: FireBaseTagManager,
        tagContext: TagContext,
        onlinePreferences: OnlinePreferences,
        userProfile: UserProfile,
        retailMediaUseCase: RetailMediaUseCase,
        pixieTagManager: PixieTagManager,
        context: Context,
        winePartnerProvider: WinePartnerProvider
    ): TagManager {
        return TagManager(
            tagLooper = tagLooper,
            batchTagManager = batchTagManager,
            dynatraceTagManager = dynatraceTagManager,
            adjustTagManager = adjustTagManager,
            isDynatraceEnabled = BuildConfig.DYNATRACE_ENABLED,
            contentSquareTagManager = contentSquareTagManager,
            fireBaseTagManager = fireBaseTagManager,
            onlinePreferences = onlinePreferences,
            userProfile = userProfile,
            tagContext = tagContext,
            retailMediaUseCase = retailMediaUseCase,
            pixieTagManager = pixieTagManager,
            context = context,
            winePartnerProvider = winePartnerProvider
        )
    }

    @Provides
    @Singleton
    fun provideUserQueryDao(monInterDatabase: MonInterDatabase): UserQueryDao {
        return monInterDatabase.userQueryDao()
    }

    @Provides
    @Singleton
    fun provideUserLastSearchQueriesRepository(userQueryDao: UserQueryDao):
        UserLastSearchQueriesRepository {
        return LocalUserQueryRepository(userQueryDao)
    }

    @Provides
    @Singleton
    fun provideFireBaseAnalytics(application: Context): FirebaseAnalytics {
        return FirebaseAnalytics.getInstance(application)
    }

    @Provides
    @Singleton
    fun provideAssetsManager(context: Context): AssetManager = context.assets

    @Provides
    @Singleton
    fun provideTgtgRepository(
        assetsManager: AssetManager,
        remoteConfigApi: RemoteConfigContract
    ): TGTGRepository =
        if (FeatureFlippingConfig.isTooGoodToGoRemoteEnabled()) TGTGRepositoryImpl(remoteConfigApi)
        else TGTGRepositoryImplLegacy(assetsManager)

    @Provides
    @Singleton
    fun provideLuckyCartRepository(
        luckCartApi: LuckyCartApi,
        luckyCartGameApi: LuckyCartGameApi,
        onlinePreferences: OnlinePreferences,
        luckyCartShopperEventsApi: LuckyCartShopperEventsApi,
        luckyCartShopperExperienceApi: LuckyCartShopperExperienceApi
    ): LuckyCartRepository = LuckyCartRepositoryImpl(
        luckyCartApi = luckCartApi,
        luckyCartGameApi = luckyCartGameApi,
        onlinePreferences = onlinePreferences,
        shopperEventsApi = luckyCartShopperEventsApi,
        shopperExperienceApi = luckyCartShopperExperienceApi,
        siteKey = BuildConfig.LUCKY_CART_SITE_KEY
    )

    @Provides
    @Singleton
    fun provideHomeRowRemote(
        remoteConfigApi: RemoteConfigContract,
        onlinePreferences: OnlinePreferences
    ): RemoteHomeRowRepo = RemoteHomeRowRepoImpl(remoteConfigApi, onlinePreferences)

    @Provides
    @Singleton
    fun provideRemoteAssetsRepo(): RemoteAssetsRepo = RemoteAssetsRepoImpl()

    @Provides
    @Singleton
    fun provideRemotePilotPdvRepo(remoteConfigApi: RemoteConfigContract): RemotePilotPdvRepo =
        RemotePilotPdvRepoImpl(remoteConfigApi)

    @Provides
    @Singleton
    fun provideWordingCache(gson: Gson, diskLruCache: DiskLruCache): Cache<WordingCache> {
        return LRUPersistentCache(
            gson,
            WordingCache::class.java,
            diskLruCache,
            defaultTtl = TTL.expiringOnNextHour(),
            shouldExpire = false
        )
    }

    @Provides
    @Singleton
    fun provideWordingRemoteRepository(
        remoteConfigContract: RemoteConfigContract,
        cache: Cache<WordingCache>
    ): WordingRepository {
        return WordingRepositoryImp(remoteConfigContract, cache)
    }

    @Provides
    @Singleton
    fun provideBatchFetcher(application: Context): BatchInboxFetcher =
        Batch.Inbox.getFetcher(application)

    @Provides
    @Singleton
    fun provideNotificationRepository(
        batchInboxFetcher: BatchInboxFetcher,
        context: Context
    ): NotificationRepository = NotificationRepositoryImpl(batchInboxFetcher, context)

    @Provides
    @Singleton
    fun provideFeatureFlippgingRepository(remoteConfigContract: RemoteConfigContract):
        FeatureFlippingRepository =
        FeatureFlippingRepositoryImp(remoteConfigContract)

    @Provides
    @Singleton
    fun providePaymentValidationRepository(paymentApi: PaymentApi): PaymentRepository {
        return PaymentRepositoryImpl(paymentApi)
    }

    @Provides
    @Singleton
    fun provideAppVersionStatusRepository(
        appVersionStatusApi: VersionStatusApi,
        remoteConfigContract: RemoteConfigContract
    ): VersionStatusRepo {
        return VersionStatusRepoImpl(appVersionStatusApi, remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideUserCacheService(
        productSearchRepository: ProductSearchRepository,
        favouriteListsRepository: FavouriteListsRepository,
        onlinePreference: OnlinePreferences,
        storesManager: UserStoresManager
    ): UserCacheService {
        return UserCacheService(
            productSearchRepository,
            favouriteListsRepository,
            onlinePreference,
            storesManager
        )
    }

    @Provides
    @Singleton
    fun provideSuggestionsRemoteRepository(remoteConfigContract: RemoteConfigContract):
        SuggestionsConfigRepository {
        return SuggestionsConfigRepositoryImpl(remoteConfigContract)
    }

    @Provides
    @Singleton
    @ValidationErrorQualifier
    fun provideValidationErrorMapper(gson: Gson): ErrorMapper = ValidationErrorMapper(gson)

    @Provides
    @Singleton
    @OrderErrorQualifier
    fun provideOrderErrorMapper(): ErrorMapper = OrderErrorMapper()

    @Provides
    @Singleton
    fun provideOnboardingRepository(context: Context): OnboardingRepository =
        SharedPreferenceOnboardingRepository(context)

    @Provides
    fun provideStickersOperationsCache(): Cache<List<StickersOperation>> =
        InMemoryCache(TTL.expiringOnNextHour())

    @Provides
    @Singleton
    fun provideStickersOperationsRepository(
        loyaltyApi: LoyaltyApi,
        cache: Cache<List<StickersOperation>>
    ): StickersOperationsRepository {
        return NetworkStickersOperationsRepository(loyaltyApi = loyaltyApi, cache = cache)
    }

    @Provides
    @Singleton
    fun provideDynamicUiRepository(remoteConfigContract: RemoteConfigContract):
        DynamicUiRepository {
        return DynamicUiRepositoryImp(remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideRemoteBannersRepository(
        remoteConfigContract: RemoteConfigContract,
        gson: Gson
    ): RemoteBannersRepository {
        return RemoteBannersRepositoryImpl(remoteConfigContract, gson)
    }

    @Provides
    @Singleton
    fun provideResetAppDataManager(
        onlinePreferences: OnlinePreferences,
        preferencesStorage: PreferencesStorage,
        monInterDatabase: MonInterDatabase,
        smartConsoPreferencesQuestionnaireDataBase: SmartConsoPreferencesQuestionnaireDataBase,
        newsletterOptionsStorage: LocalNewsletterOptionsStorage,
        userLocalStoreRepository: UserLocalStoreRepository
    ): ResetAppDataManager {
        return ResetAppDataManagerImp(
            onlinePreferences,
            preferencesStorage,
            monInterDatabase,
            smartConsoPreferencesQuestionnaireDataBase,
            userLocalStoreRepository,
            newsletterOptionsStorage
        )
    }

    @Provides
    @Singleton
    fun provideRemoteActionsRepository(remoteConfigContract: RemoteConfigContract):
        RemoteActionsRepository {
        return RemoteActionsRepositoryImp(remoteConfigContract)
    }

    @Provides
    fun provideGasStationCache(): Cache<List<GasPrice>> = InMemoryCache(TTL.expiringOnNextHour())

    @Provides
    @Singleton
    fun provideGasStationRepository(
        gasStationApi: GasStationApi,
        cache: Cache<List<GasPrice>>
    ): GasStationRepository {
        return GasStationRepositoryImp(gasStationApi, cache)
    }

    @Provides
    @Singleton
    fun provideUserMemoDataBase(application: Application): MemoDatabase {
        return Room.databaseBuilder(application, MemoDatabase::class.java, "UserMemoDataBase")
            .build()
    }

    @Provides
    @Singleton
    fun provideUserMemoDao(memoDatabase: MemoDatabase): MemoDao {
        return memoDatabase.memoDatabase()
    }

    @Provides
    @Singleton
    fun provideUserMemoRepository(memoDao: MemoDao): UserMemoRepository {
        return UserMemoRepositoryImp(memoDao)
    }

    @Provides
    @Singleton
    fun provideRemoteOrderStatusRepository(remoteConfigContract: RemoteConfigContract):
        RemoteOrderStatusRepository {
        return RemoteOrderStatusRepositoryImpl(remoteConfigContract)
    }

    @Singleton
    @Provides
    fun provideAuthStateManager(
        securedSharedPref: SecuredSharedPref,
        exceptionReporter: ExceptionReporter,
        urlEnvConfig: UrlEnvConfig
    ): AuthStateManager {
        return AuthStateManager(
            securedSharedPref,
            exceptionReporter,
            urlEnvConfig.itmConnectBaseUrl
        )
    }

    @Singleton
    @Provides
    fun provideAuthStateRepository(authStateManager: AuthStateManager): AuthStateRepository {
        return authStateManager
    }

    @Provides
    @Singleton
    fun provideOnboardingTemplatesRepo(remoteConfigContract: RemoteConfigContract):
        RemoteOnboardingTemplatesRepo {
        return RemoteOnboardingTemplatesImpl(remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideRemoteParamsRepository(remoteConfigContract: RemoteConfigContract):
        RemoteParamsRepository {
        return RemoteParamsRepositoryImp(remoteConfigContract)
    }

    @Provides
    @Singleton
    fun provideRecommendationRepository(
        searchApi: ProductSearchApi,
        scoreLevelsRepository: ScoreLevelsRepository
    ): RecommendationRepository {
        return RecommendationRepositoryImp(searchApi, scoreLevelsRepository)
    }

    @Provides
    @Singleton
    fun provideIncidentsRepository(
        remoteConfigContract: RemoteConfigContract,
        gson: Gson,
        @Named("incident") remoteDataBaseContract: RemoteDataBaseContract,
        preferencesStorage: PreferencesStorage
    ): IncidentsRepository {
        return IncidentsRepositoryImp(
            remoteConfigContract,
            preferencesStorage,
            gson,
            remoteDataBaseContract
        )
    }

    @Provides
    @Singleton
    fun provideResetPasswordRepository(
        accountApi: AccountApi,
        gson: Gson
    ): ResetPasswordRepository = ResetPasswordRepositoryImp(accountApi, gson)

    @Provides
    @Singleton
    fun provideRecommendationParamsRepository(): RecommendationParamsRepository =
        RecommendationParamsRepositoryImp()

    @Provides
    @Singleton
    fun provideRetailMediaRepository(
        xanderApi: XanderApi,
        gson: Gson,
        okHttpClient: OkHttpClient,
        uniqueIdGenerator: UniqueIdGenerator
    ): RetailMediaRepository {
        return RetailMediaRepositoryImp(
            xanderApi = xanderApi,
            gson = gson,
            okHttpClient = okHttpClient,
            uniqueIdGenerator = uniqueIdGenerator
        )
    }

    @Provides
    @Singleton
    fun provideMkpSellerContactRepository(
        mkpSellerContactApi: MkpSellerContactApi
    ): MkpSellerContactRepository {
        return MkpSellerContactRepositoryImpl(
            mkpSellerContactApi
        )
    }

    @Provides
    @Singleton
    fun provideMkpSellerInfoRepository(
        mkpSellerInfoApi: MkpSellerInfoApi
    ): MkpSellerInfoRepository {
        return MkpSellerRepositoryImpl(mkpSellerInfoApi)
    }

    @Provides
    fun provideGeolocationRepository(
        geolocationApi: GeolocationApi
    ): GeolocationRepository = GeolocationRepositoryImpl(geolocationApi)

    @Provides
    fun provideSearchAddressSuggestionRepository(
        placeSearch: PlaceSearch,
        locationSource: LocationSource,
        geolocationRepository: GeolocationRepository
    ): SearchAddressSuggestionRepository =
        if (FeatureFlippingConfig.isStoreLocatorDqeSearchEnabled()) {
            DqeSearchAddressSuggestionRepository(
                geolocationRepository = geolocationRepository,
                fallback = GooglePlaceSearchAddressSuggestionRepository(
                    placeSearch = placeSearch,
                    locationSource = locationSource
                )
            )
        } else {
            GooglePlaceSearchAddressSuggestionRepository(
                placeSearch = placeSearch,
                locationSource = locationSource
            )
        }

    @Provides
    fun provideStoreSearchAddressRepository(
        geolocationRepository: GeolocationRepository,
        placeSearch: PlaceSearch
    ): StoreSearchAddressRepository =
        if (FeatureFlippingConfig.isStoreLocatorDqeSearchEnabled()) {
            DqePlaceSearchRepository(
                geolocationRepository = geolocationRepository,
                fallbackRepository = GooglePlaceSearchRepository(placeSearch = placeSearch)
            )
        } else {
            GooglePlaceSearchRepository(placeSearch = placeSearch)
        }

    @Provides
    fun provideServerCartsRepository(
        cartApi: CartApi,
        gson: Gson
    ): ServerCartsRepository = ServerCartsRepositoryImpl(
        cartApi = cartApi,
        gson = gson
    )

    @Provides
    @Singleton
    fun provideCartSyncerJobRepository(): CartsSyncerJobsRepository =
        CartsSyncerJobsRepositoryImpl(appScope = GlobalScope)

    @Provides
    fun provideMkpSellerRatingRepository(
        mkpSellerRatingApi: MkpSellerRatingApi,
        gson: Gson
    ):
        MkpSellerRatingRepository = MkpSellerRatingRepositoryImpl(
        mkpSellerRatingApi,
        gson
    )

    @Provides
    fun provideMkpSellerOfferRepository(
        sellerProductApi: MkpSellerProductApi
    ): MkpSellerOfferRepository {
        return MkpSellerOfferRepository(
            sellerProductApi = sellerProductApi
        )
    }
}
