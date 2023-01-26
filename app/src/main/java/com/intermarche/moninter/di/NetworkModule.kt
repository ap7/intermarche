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
import com.intermarche.moninter.data.network.bilanconso.BilanConsoApi
import com.intermarche.moninter.data.network.cart.CartApi
import com.intermarche.moninter.data.network.checkout.CheckoutTunnelApi
import com.intermarche.moninter.data.network.community.CommunityApi
import com.intermarche.moninter.data.network.datalayer.DataLayerApi
import com.intermarche.moninter.data.network.discount.DiscountCodeApi
import com.intermarche.moninter.data.network.dmp.DmpApi
import com.intermarche.moninter.data.network.dmp.DmpRepositoryImp
import com.intermarche.moninter.data.network.favourite.FavouriteListsApi
import com.intermarche.moninter.data.network.gasstation.GasStationApi
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.loyalty.voucher.VoucherApi
import com.intermarche.moninter.data.network.mkp.seller.offer.MkpSellerProductApi
import com.intermarche.moninter.data.network.offers.CustomOffersApi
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
import com.intermarche.moninter.data.network.store.prospectus.ProspectusITMApi
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.data.network.versioning.AppVersioningApi
import com.intermarche.moninter.data.network.versionstatus.VersionStatusApi
import com.intermarche.moninter.data.payment.PaymentApi
import com.intermarche.moninter.data.remotedatabase.RemoteDataBaseContract
import com.intermarche.moninter.data.retailmedia.XanderApi
import com.intermarche.moninter.data.retailmedia.XanderCookieJar
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.dmp.DmpRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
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
import java.io.File
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Named
import javax.inject.Singleton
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

@Suppress("LargeClass")
@Module
class NetworkModule {
    companion object {
        const val CONNECTION_TIMEOUT = 10L
        const val READ_TIMEOUT = 10L
        const val DEBUG_LONG_CONNECTION_TIMEOUT = 30L
        const val DEBUG_LONG_READ_TIMEOUT = 30L
        const val DATADOME_USER_AGENT = "BLOCKUA"
        const val USER_AGENT_HEADER = "User-Agent"
        const val USER_AGENT_ITM = "itm-android"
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
        exceptionReporter: ExceptionReporter
    ): TokenProvider {
        return ItmConnectTokenProvider(authStateManager, authorizationService, exceptionReporter)
    }

    @Provides
    @Singleton
    fun provideItmInterceptor(
        tokenProvider: TokenProvider,
        reporter: ExceptionReporter,
        onlinePreferences: OnlinePreferences,
        uniqueIdGenerator: UniqueIdGenerator
    ) =
        ItmInterceptor(
            tokenProvider,
            ItmInterceptor.Config(BuildConfig.PLATFORM_ID, BuildConfig.HEADER_VERSION),
            reporter,
            onlinePreferences,
            uniqueIdGenerator
        )

    @Provides
    @Singleton
    fun provideDataDomeSdkInstance(application: Application): DataDomeSDK.Builder {
        return DataDomeSDK.with(
            application,
            BuildConfig.DATA_DOME_API_KEY,
            BuildConfig.VERSION_NAME
        ).apply {
            if (FeatureFlippingConfig.isDatadomeUserAgentEnabled()) {
                agent(DATADOME_USER_AGENT)
            }
        }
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
        dataDomeInterceptor: DataDomeInterceptor
    ): OkHttpClient {
        val builder = Builder()
            .connectTimeout(
                if (BuildConfig.DEBUG && FeatureFlippingConfig.isLongRequestTimeoutEnabled()) {
                    DEBUG_LONG_CONNECTION_TIMEOUT
                } else CONNECTION_TIMEOUT,
                SECONDS
            )
            .readTimeout(
                if (BuildConfig.DEBUG && FeatureFlippingConfig.isLongRequestTimeoutEnabled()) {
                    DEBUG_LONG_READ_TIMEOUT
                } else READ_TIMEOUT,
                SECONDS
            )
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                }
            )
            .addInterceptor(itmInterceptor)
            .addNetworkInterceptor { chain ->
                val request = chain.request()
                chain.proceed(
                    request.newBuilder()
                        .header(USER_AGENT_HEADER, "$USER_AGENT_ITM-v${BuildConfig.VERSION_NAME}")
                        .build()
                )
            }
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
                .build()
        )
    }

    @Provides
    @Singleton
    @Named("LuckyCartHttpClient")
    fun provideLuckyCartHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(CONNECTION_TIMEOUT, SECONDS)
            .readTimeout(READ_TIMEOUT, SECONDS)
            .addNetworkInterceptor { chain ->
                val request = chain.request()
                chain.proceed(
                    request.newBuilder()
                        .header(USER_AGENT_HEADER, "$USER_AGENT_ITM-v${BuildConfig.VERSION_NAME}")
                        .build()
                )
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                }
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
        gsonConverterFactory: GsonConverterFactory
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
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): AccountApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.accountApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(AccountApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountIdentityApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): AccountIdentityApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.accountApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(AccountIdentityApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCustomOffersApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): CustomOffersApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.accountApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(CustomOffersApi::class.java)
    }

    @Provides
    fun provideCommunityApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): CommunityApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.accountApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(CommunityApi::class.java)
    }

    @Provides
    fun provideTicketsApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): TicketsApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.consommateurBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(TicketsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGeolocationApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): GeolocationApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.geolocationApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(GeolocationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): ProductSearchApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.productApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(ProductSearchApi::class.java)
    }

    @Provides
    @Singleton
    fun provideStoreApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): StoreApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.storeApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(StoreApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCartApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): CartApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.cartApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(CartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCheckoutTunnelApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): CheckoutTunnelApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.checkoutTunnelApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(CheckoutTunnelApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductCategoryApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): ProductCategoryApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.productCategoryApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(ProductCategoryApi::class.java)
    }

    @Provides
    fun provideLoyaltyApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): LoyaltyApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.loyaltyApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(LoyaltyApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppVersioningApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): AppVersioningApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.appVersionApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(AppVersioningApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProspectusWsApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): ProspectusITMApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.prospectusWsApi,
            gsonConverterFactory = gsonConverterFactory
        ).create(ProspectusITMApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOrdersPlacedApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): OrdersPlacedApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.ordersPlacedApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(OrdersPlacedApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMkpSellerContactApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): MkpSellerContactApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.dataLayerUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(MkpSellerContactApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDicountCodeApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): DiscountCodeApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.ordersPlacedApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(DiscountCodeApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCouponApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): CouponApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.couponApiBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(CouponApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTermsOfServiceApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): TermsOfServiceApi {
        return buildRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = urlEnvConfig.termsOfServiceUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(TermsOfServiceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideVoucherApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): VoucherApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.catalinaBaseUrl, gsonConverterFactory)
            .create(VoucherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFavouriteListsApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): FavouriteListsApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.favouriteListsUrl, gsonConverterFactory)
            .create(FavouriteListsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideShopAnimationsApi(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory,
        urlEnvConfig: UrlEnvConfig
    ): ShopAnimationsApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.animationsApiBaseUrl, gsonConverterFactory)
            .create(ShopAnimationsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSavApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): SavApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.accountApiBaseUrl, gsonConverterFactory)
            .create(SavApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDataLayerApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): DataLayerApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.dataLayerUrl, gsonConverterFactory)
            .create(DataLayerApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLuckyCartApi(
        @Named("LuckyCartHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): LuckyCartApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.luckyCartBaseUrl, gsonConverterFactory)
            .create(LuckyCartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLuckyCartGameApi(
        @Named("LuckyCartHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): LuckyCartGameApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.luckyCartGameUrl, gsonConverterFactory)
            .create(LuckyCartGameApi::class.java)
    }

    @Provides
    fun provideLuckyCartShopperEventsApi(
        @Named("LuckyCartHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): LuckyCartShopperEventsApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.luckyCartShopperEventsUrl,
            gsonConverterFactory
        ).create(LuckyCartShopperEventsApi::class.java)
    }

    @Provides
    fun provideLuckyCartShopperExperienceApi(
        @Named("LuckyCartHttpClient") okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): LuckyCartShopperExperienceApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.luckyCartShopperExperienceUrl,
            gsonConverterFactory
        ).create(LuckyCartShopperExperienceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRemoteConfigContract(
        @BackgroundDispatcher
        backgroundDispatcher: CoroutineDispatcher
    ): RemoteConfigContract {
        val isDebugMode = BuildConfig.DEBUG
        return RemoteConfigApi(
            if (isDebugMode) 60 else (60 * 15).toLong(),
            R.xml.remote_config_defaults,
            backgroundDispatcher
        ) // 1 minute for debug and for users the refresh will be every 15 minutes.
    }

    @Provides
    @Singleton
    fun provideSmartConsoPreferencesApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): SmartConsoPreferencesApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.smartConsoPrefrencesUrl,
            gsonConverterFactory
        ).create(SmartConsoPreferencesApi::class.java)
    }

    @Provides
    @Singleton
    fun provideBilanConsoApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): BilanConsoApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.consommateurBaseUrl,
            gsonConverterFactory
        ).create(BilanConsoApi::class.java)
    }

    @Provides
    fun provideSmartConsoPreferncesRepository(
        smartConsoPrefrencesApi: SmartConsoPreferencesApi,
        questionnaireDao: SmartConsoPreferencesQuestionnaireDao,
        exceptionReporter: ExceptionReporter,
        userCacheService: UserCacheService
    ): SmartConsoPreferencesRepository {
        return SmartConsoPresencesRepositoryImp(
            smartConsoPrefrencesApi,
            questionnaireDao,
            exceptionReporter,
            userCacheService
        )
    }

    @Provides
    @Singleton
    fun provideQuestionnairePreferencesRepository(remoteConfigContract: RemoteConfigContract): SmartConsoPreferencesQuestionnaireRepository =
        SmartConsoPreferencesQuestionnaireRepositoryImp(remoteConfigContract)

    @Provides
    @Singleton
    fun providePaymentApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): PaymentApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.paymentBaseUrl, gsonConverterFactory)
            .create(PaymentApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppVersionStatusApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): VersionStatusApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.appVersionBaseUrl, gsonConverterFactory)
            .create(VersionStatusApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGasStationApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): GasStationApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.gasStationBaseUrl, gsonConverterFactory)
            .create(GasStationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDmpApi(
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory,
        okHttpClient: OkHttpClient
    ): DmpApi {
        return buildRetrofit(okHttpClient, urlEnvConfig.dmpBaseUrl, gsonConverterFactory)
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
        xanderCookiesManager: XanderCookieJar
    ): XanderApi {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(
                CONNECTION_TIMEOUT,
                SECONDS
            )
            .readTimeout(
                READ_TIMEOUT,
                SECONDS
            )
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                }
            )
            .cookieJar(xanderCookiesManager)
            .build()
        return buildRetrofit(okHttpClient, urlEnvConfig.xanderApiBaseUrl, gsonConverterFactory)
            .create(XanderApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMkpSellerApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): MkpSellerInfoApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.mkpSellerBaseUrl,
            gsonConverterFactory = gsonConverterFactory
        ).create(MkpSellerInfoApi::class.java)
    }

    @Provides
    fun provideMkpSellerRatingApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): MkpSellerRatingApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.mkpSellerRatingBaseUrl,
            gsonConverterFactory
        ).create(MkpSellerRatingApi::class.java)
    }

    @Provides
    fun provideMkpSellerProductApi(
        okHttpClient: OkHttpClient,
        urlEnvConfig: UrlEnvConfig,
        gsonConverterFactory: GsonConverterFactory
    ): MkpSellerProductApi {
        return buildRetrofit(
            okHttpClient,
            urlEnvConfig.productApiBaseUrl,
            gsonConverterFactory
        ).create(MkpSellerProductApi::class.java)
    }

    @Provides
    @Named("incident")
    @Singleton
    fun provideIncidentRemoteDataBaseContract(urlEnvConfig: UrlEnvConfig): RemoteDataBaseContract {
        return RemoteDataBaseContract(urlEnvConfig.remoteIncidentDataBaseUrl)
    }
}
