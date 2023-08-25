package com.intermarche.moninter.di

import android.app.Application
import androidx.annotation.Nullable
import co.datadome.sdk.DataDomeInterceptor
import co.datadome.sdk.DataDomeSDK
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.advertisement.LuckyCartApi
import com.intermarche.moninter.data.advertisement.LuckyCartGameApi
import com.intermarche.moninter.data.advertisement.luckycartevents.LuckyCartShopperEventsApi
import com.intermarche.moninter.data.advertisement.luckycartshopperexperience.LuckyCartShopperExperienceApi
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.mkpsellerpinfo.MkpSellerInfoApi
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.data.network.RxJava2ErrorHandlingCallAdapterFactory
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.AccountIdentityApi
import com.intermarche.moninter.data.network.account.management.CouponApi
import com.intermarche.moninter.data.network.account.orders.TicketsApi
import com.intermarche.moninter.data.network.account.sav.SavApi
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireDao
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.advantages.AdvantagesAPI
import com.intermarche.moninter.data.network.bilanconso.BilanConsoApi
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.data.network.checkout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.community.CommunityApi
import com.intermarche.moninter.data.network.datalayer.DataLayerApi
import com.intermarche.moninter.data.network.discount.DiscountCodeApi
import com.intermarche.moninter.data.network.dmp.DmpApi
import com.intermarche.moninter.data.network.dmp.DmpRepositoryImp
import com.intermarche.moninter.data.network.favourite.FavouriteListsApi
import com.intermarche.moninter.data.network.games.GamesApi
import com.intermarche.moninter.data.network.gasstation.GasStationApi
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerProductApi
import com.intermarche.moninter.data.network.order.OrdersPlacedApi
import com.intermarche.moninter.data.network.order.marketplace.contact.MkpSellerContactApi
import com.intermarche.moninter.data.network.order.marketplace.rating.MkpSellerRatingApi
import com.intermarche.moninter.data.network.product.category.ProductCategoryApi
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.remoteconfig.RemoteConfigApi
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationsApi
import com.intermarche.moninter.data.network.smartconso.SmartConsoPreferencesApi
import com.intermarche.moninter.data.network.smartconso.SmartConsoPreferencesQuestionnaireRepositoryImp
import com.intermarche.moninter.data.network.smartconso.SmartConsoPresencesRepositoryImp
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.delivery.DeliveryApi
import com.intermarche.moninter.data.network.store.prospectus.ProspectusITMApi
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.data.network.versioning.AppVersioningApi
import com.intermarche.moninter.data.network.versionstatus.VersionStatusApi
import com.intermarche.moninter.data.payment.PaymentApi
import com.intermarche.moninter.data.product.endcap.EndCapApi
import com.intermarche.moninter.data.product.promotionbloc.ConsumerPromotionProductApi
import com.intermarche.moninter.data.remotedatabase.RemoteDataBaseContract
import com.intermarche.moninter.data.retailmedia.XanderApi
import com.intermarche.moninter.data.retailmedia.XanderCookieJar
import com.intermarche.moninter.data.retailmedia.s2s.network.RetailMediaAdsApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.dmp.DmpRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ItmConnectTokenProvider
import com.intermarche.moninter.tools.debugger.DebugNetworkProviderFactory
import com.intermarche.moninter.tools.environmentswitch.DynatraceEnvConfig
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import net.openid.appauth.AuthorizationService
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level.BODY
import okhttp3.logging.HttpLoggingInterceptor.Level.NONE
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Named
import javax.inject.Singleton

@Suppress("LargeClass")
@Module
class NetworkModule {
    companion object {
        const val CONNECTION_TIMEOUT = 10L
        const val READ_TIMEOUT = 10L
        const val DEBUG_LONG_CONNECTION_TIMEOUT = 30L
        const val DEBUG_LONG_READ_TIMEOUT = 30L
        private const val DATADOME_USER_AGENT = "BLOCKUA"
        const val USER_AGENT_HEADER = "User-Agent"
        const val USER_AGENT_ITM = "itm-android"

        const val RETROFIT_ITM_PROVIDER_NAME = "retrofit_itm"
        const val RETROFIT_CATALINA_PROVIDER_NAME = "retrofit_catalina"
        const val RETROFIT_LUCKY_CART_PROVIDER_NAME = "retrofit_luckyCart"
        const val RETROFIT_LUCKY_CART_GAME_PROVIDER_NAME = "retrofit_luckyCart_game"
        const val RETROFIT_LUCKY_CART_EVENT_SHOPPER_PROVIDER_NAME = "retrofit_event_shopper"
        const val RETROFIT_LUCKY_CART_EXPERIENCE_SHOPPER_PROVIDER_NAME =
            "retrofit_lucky_cart_experience_shoper_provider"

        const val Retrofit_DMP_NAME =
            "retrofit_dmp_name"
    }

    @Provides
    @Singleton
    fun provideHttpCache(application: Application): Cache {
        val cacheSize = 10 * 1024 * 1024 // i.e. 10Mo
        return Cache(File("${application.cacheDir}/okhttp"), cacheSize.toLong())
    }

    @Provides
    @Singleton
    fun provideTokenProvider(
        authStateManager: AuthStateManager,
        authorizationService: AuthorizationService,
        exceptionReporter: ExceptionReporter,
    ): TokenProvider {
        return ItmConnectTokenProvider(authStateManager, authorizationService, exceptionReporter)
    }

    @Provides
    @Singleton
    fun provideItmInterceptor(
        tokenProvider: TokenProvider,
        reporter: ExceptionReporter,
        onlinePreferences: OnlinePreferences,
        uniqueIdGenerator: UniqueIdGenerator,
        urlEnvConfig: UrlEnvConfig,
    ) =
        ItmInterceptor(
            tokenProvider = tokenProvider,
            config = ItmInterceptor.Config(BuildConfig.PLATFORM_ID, BuildConfig.HEADER_VERSION),
            reporter = reporter,
            onlinePreferences = onlinePreferences,
            uniqueIdGenerator = uniqueIdGenerator,
            authorizationDomain = urlEnvConfig.baseAuthorizationDomain,
            partnerTrackingProvider = PartnerTrackingContextCollector.defaultTrackingProvider,

        )

    @Provides
    @Singleton
    fun provideDataDomeSdkInstance(application: Application): DataDomeSDK.Builder {
        return DataDomeSDK.with(
            application,
            BuildConfig.DATA_DOME_API_KEY,
            BuildConfig.VERSION_NAME,
        ).apply {
            if (FeatureFlippingConfig.isDatadomeUserAgentEnabled()) {
                agent(DATADOME_USER_AGENT)
            }
        }
    }

    @Provides
    @Singleton
    @Named(RETROFIT_ITM_PROVIDER_NAME)
    fun provideRetrofitItmApi(
        urlEnvConfig: UrlEnvConfig,
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(okHttpClient, urlEnvConfig.baseUrl, gsonConverterFactory)
    }

    @Provides
    @Singleton
    @Named(RETROFIT_CATALINA_PROVIDER_NAME)
    fun provideRetrofitCatalinaApi(
        urlEnvConfig: UrlEnvConfig,
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(okHttpClient, urlEnvConfig.catalinaBaseUrl, gsonConverterFactory)
    }

    @Provides
    @Singleton
    @Named(RETROFIT_LUCKY_CART_PROVIDER_NAME)
    fun provideLuckyCartRetrofit(
        @Named("defaultHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(okHttpClient, urlEnvConfig.luckyCartBaseUrl, gsonConverterFactory)
    }

    @Provides
    @Singleton
    @Named(RETROFIT_LUCKY_CART_GAME_PROVIDER_NAME)
    fun provideLuckyCartGameRetrofit(
        @Named("defaultHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(okHttpClient, urlEnvConfig.luckyCartGameUrl, gsonConverterFactory)
    }

    @Provides
    @Singleton
    @Named(RETROFIT_LUCKY_CART_EVENT_SHOPPER_PROVIDER_NAME)
    fun provideLuckyCartShopperEventRetrofit(
        @Named("defaultHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.luckyCartShopperEventsUrl,
            gsonConverterFactory,
        )
    }

    @Provides
    @Singleton
    @Named(RETROFIT_LUCKY_CART_EXPERIENCE_SHOPPER_PROVIDER_NAME)
    fun provideLuckyCartExperienceShopperRetrofit(
        @Named("defaultHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.luckyCartShopperExperienceUrl,
            gsonConverterFactory,
        )
    }

    @Provides
    @Singleton
    @Named(Retrofit_DMP_NAME)
    fun provideDmpRetrofit(
        @Named("defaultHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.dmpBaseUrl,
            gsonConverterFactory,
        )
    }

    @Provides
    @Singleton
    fun provideDataDomeInterceptor(application: Application, dataDomeSdk: DataDomeSDK.Builder) =
        DataDomeInterceptor(application, dataDomeSdk)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        cache: Cache,
        itmInterceptor: ItmInterceptor,
        dataDomeInterceptor: DataDomeInterceptor,
    ): OkHttpClient {
        val builder = Builder()
            .connectTimeout(
                if (BuildConfig.DEBUG && FeatureFlippingConfig.isLongRequestTimeoutEnabled()) {
                    DEBUG_LONG_CONNECTION_TIMEOUT
                } else {
                    CONNECTION_TIMEOUT
                },
                SECONDS,
            )
            .readTimeout(
                if (BuildConfig.DEBUG && FeatureFlippingConfig.isLongRequestTimeoutEnabled()) {
                    DEBUG_LONG_READ_TIMEOUT
                } else {
                    READ_TIMEOUT
                },
                SECONDS,
            )
            .addInterceptor(itmInterceptor)
            .addNetworkInterceptor { chain ->
                val request = chain.request()
                chain.proceed(
                    request.newBuilder()
                        .header(USER_AGENT_HEADER, "$USER_AGENT_ITM-v${BuildConfig.VERSION_NAME}")
                        .build(),
                )
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                },
            )
            .cache(cache)
        if (FeatureFlippingConfig.isDatadomeEnabled()) {
            builder.addInterceptor(dataDomeInterceptor)
            if (FeatureFlippingConfig.isDatadomeUserAgentEnabled()) {
                builder.addNetworkInterceptor(this@NetworkModule::addDatadomeHeader)
            }
        }
        if (BuildConfig.DEBUG) {
            DebugNetworkProviderFactory().create().getDebugInterceptorOrNull()?.let {
                builder.addNetworkInterceptor(it)
            }
        }

        return builder.build()
    }

    private fun addDatadomeHeader(chain: Interceptor.Chain): Response {
        return chain.proceed(
            chain.request()
                .newBuilder()
                .header("User-Agent", DATADOME_USER_AGENT)
                .build(),
        )
    }

    @Provides
    @Singleton
    @Named("defaultHttpClient")
    fun provideDefaultOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(CONNECTION_TIMEOUT, SECONDS)
            .readTimeout(READ_TIMEOUT, SECONDS)
            .addNetworkInterceptor { chain ->
                val request = chain.request()
                chain.proceed(
                    request.newBuilder()
                        .header(USER_AGENT_HEADER, "$USER_AGENT_ITM-v${BuildConfig.VERSION_NAME}")
                        .build(),
                )
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                },
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideGsonConverterFactory(gson: Gson): GsonConverterFactory {
        return GsonConverterFactory.create(gson)
    }

    private fun buildRetrofit(
        okHttpClient: OkHttpClient,
        baseUrl: String,
        gsonConverterFactory: GsonConverterFactory,
    ): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(gsonConverterFactory)
            .baseUrl(baseUrl)
            .addCallAdapterFactory(RxJava2ErrorHandlingCallAdapterFactory.create())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideWSConfig(): UrlEnvConfig {
        return LocalEnvironmentSwitch.selectedEnvironment().urlEnvConfig
    }

    @Provides
    @Nullable
    fun provideDynatraceConfig(): DynatraceEnvConfig? {
        return LocalEnvironmentSwitch.selectedEnvironment().dynatraceEnvConfig
    }

    @Provides
    @Singleton
    fun provideAccountApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): AccountApi {
        return retrofit.create(AccountApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountIdentityApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): AccountIdentityApi {
        return retrofit.create(AccountIdentityApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCustomOffersApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): AdvantagesAPI {
        return retrofit.create(AdvantagesAPI::class.java)
    }

    @Provides
    fun provideCommunityApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): CommunityApi {
        return retrofit.create(CommunityApi::class.java)
    }

    @Provides
    fun provideTicketsApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): TicketsApi {
        return retrofit.create(TicketsApi::class.java)
    }

    @Provides
    fun provideGamesApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): GamesApi {
        return retrofit.create(GamesApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGeolocationApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): GeolocationApi {
        return retrofit.create(GeolocationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): ProductSearchApi {
        return retrofit.create(ProductSearchApi::class.java)
    }

    @Provides
    @Singleton
    fun provideStoreApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): StoreApi {
        return retrofit.create(StoreApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDeliveryApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): DeliveryApi {
        return retrofit.create(DeliveryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCartApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): CartApi {
        return retrofit.create(CartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCheckoutTunnelApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): CheckoutTunnelApi {
        return retrofit.create(CheckoutTunnelApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductCategoryApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): ProductCategoryApi {
        return retrofit.create(ProductCategoryApi::class.java)
    }

    @Provides
    fun provideLoyaltyApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): LoyaltyApi {
        return retrofit.create(LoyaltyApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppVersioningApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig,
    ): AppVersioningApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.appVersionApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory,
        ).create(AppVersioningApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProspectusWsApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): ProspectusITMApi {
        return retrofit.create(ProspectusITMApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOrdersPlacedApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): OrdersPlacedApi {
        return retrofit.create(OrdersPlacedApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMkpSellerContactApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): MkpSellerContactApi {
        return retrofit.create(MkpSellerContactApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDicountCodeApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): DiscountCodeApi {
        return retrofit.create(DiscountCodeApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCouponApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): CouponApi {
        return retrofit.create(CouponApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTermsOfServiceApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): TermsOfServiceApi {
        return retrofit.create(TermsOfServiceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFavouriteListsApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): FavouriteListsApi {
        return retrofit
            .create(FavouriteListsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideShopAnimationsApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): ShopAnimationsApi {
        return retrofit
            .create(ShopAnimationsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSavApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): SavApi {
        return retrofit
            .create(SavApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDataLayerApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): DataLayerApi {
        return retrofit
            .create(DataLayerApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRetailMediaAdsApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): RetailMediaAdsApi {
        return retrofit
            .create(RetailMediaAdsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLuckyCartApi(
        @Named(RETROFIT_LUCKY_CART_PROVIDER_NAME) retrofit: Retrofit,
    ): LuckyCartApi {
        return retrofit
            .create(LuckyCartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLuckyCartGameApi(
        @Named(RETROFIT_LUCKY_CART_GAME_PROVIDER_NAME) retrofit: Retrofit,
    ): LuckyCartGameApi {
        return retrofit
            .create(LuckyCartGameApi::class.java)
    }

    @Provides
    fun provideLuckyCartShopperEventsApi(
        @Named(RETROFIT_LUCKY_CART_EVENT_SHOPPER_PROVIDER_NAME) retrofit: Retrofit,
    ): LuckyCartShopperEventsApi {
        return retrofit.create(LuckyCartShopperEventsApi::class.java)
    }

    @Provides
    fun provideLuckyCartShopperExperienceApi(
        @Named(RETROFIT_LUCKY_CART_EXPERIENCE_SHOPPER_PROVIDER_NAME) retrofit: Retrofit,
    ): LuckyCartShopperExperienceApi {
        return retrofit.create(LuckyCartShopperExperienceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRemoteConfigContract(
        @BackgroundDispatcher
        backgroundDispatcher: CoroutineDispatcher,
    ): RemoteConfigContract {
        val isDebugMode = BuildConfig.DEBUG
        return RemoteConfigApi(
            if (isDebugMode) 60 else (60 * 15).toLong(),
            R.xml.remote_config_defaults,
            backgroundDispatcher,
        ) // 1 minute for debug and for users the refresh will be every 15 minutes.
    }

    @Provides
    @Singleton
    fun provideSmartConsoPreferencesApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): SmartConsoPreferencesApi {
        return retrofit.create(SmartConsoPreferencesApi::class.java)
    }

    @Provides
    @Singleton
    fun provideBilanConsoApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): BilanConsoApi {
        return retrofit.create(BilanConsoApi::class.java)
    }

    @Provides
    fun provideSmartConsoPreferncesRepository(
        smartConsoPrefrencesApi: SmartConsoPreferencesApi,
        questionnaireDao: SmartConsoPreferencesQuestionnaireDao,
        exceptionReporter: ExceptionReporter,
        userCacheService: UserCacheService,
    ): SmartConsoPreferencesRepository {
        return SmartConsoPresencesRepositoryImp(
            smartConsoPrefrencesApi,
            questionnaireDao,
            exceptionReporter,
            userCacheService,
        )
    }

    @Provides
    @Singleton
    fun provideQuestionnairePreferencesRepository(remoteConfigContract: RemoteConfigContract): SmartConsoPreferencesQuestionnaireRepository =
        SmartConsoPreferencesQuestionnaireRepositoryImp(remoteConfigContract)

    @Provides
    @Singleton
    fun providePaymentApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): PaymentApi {
        return retrofit
            .create(PaymentApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppVersionStatusApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): VersionStatusApi {
        return retrofit
            .create(VersionStatusApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGasStationApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): GasStationApi {
        return retrofit
            .create(GasStationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDmpApi(
        @Named(Retrofit_DMP_NAME) retrofit: Retrofit,
    ): DmpApi {
        return retrofit
            .create(DmpApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDmpRepository(dmpApi: DmpApi): DmpRepository = DmpRepositoryImp(dmpApi)

    @Provides
    @Singleton
    fun provideXanderCookiesManager(): XanderCookieJar = XanderCookieJar()

    @Provides
    @Singleton
    fun provideXanderApi(
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
        xanderCookiesManager: XanderCookieJar,
    ): XanderApi {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(
                CONNECTION_TIMEOUT,
                SECONDS,
            )
            .readTimeout(
                READ_TIMEOUT,
                SECONDS,
            )
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                },
            )
            .cookieJar(xanderCookiesManager)
            .build()
        return buildRetrofit(okHttpClient, urlEnvConfig.xanderApiBaseUrl, gsonConverterFactory)
            .create(XanderApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMkpSellerApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): MkpSellerInfoApi {
        return retrofit.create(MkpSellerInfoApi::class.java)
    }

    @Provides
    fun provideMkpSellerRatingApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): MkpSellerRatingApi {
        return retrofit.create(MkpSellerRatingApi::class.java)
    }

    @Provides
    fun provideMkpSellerProductApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): MkpSellerProductApi {
        return retrofit.create(MkpSellerProductApi::class.java)
    }

    @Provides
    @Named("incident")
    @Singleton
    fun provideIncidentRemoteDataBaseContract(urlEnvConfig: UrlEnvConfig): RemoteDataBaseContract {
        return RemoteDataBaseContract(urlEnvConfig.remoteIncidentDataBaseUrl)
    }

    @Provides
    fun provideEndCapApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): EndCapApi {
        return retrofit.create(EndCapApi::class.java)
    }

    @Provides
    fun provideConsumerPromotionProductApi(
        @Named(RETROFIT_ITM_PROVIDER_NAME) retrofit: Retrofit,
    ): ConsumerPromotionProductApi {
        return retrofit.create(ConsumerPromotionProductApi::class.java)
    }
}
