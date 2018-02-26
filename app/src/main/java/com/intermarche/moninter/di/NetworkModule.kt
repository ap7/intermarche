package com.intermarche.moninter.di

import android.app.Application
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.local.account.ItmConnectTokenProvider
import com.intermarche.moninter.data.local.account.OldAuthenticationTokenProvider
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.data.network.RxJava2ErrorHandlingCallAdapterFactory
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.account.signin.SignInApi
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.order.OrdersPlacedApi
import com.intermarche.moninter.data.network.product.category.ProductCategoryApi
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.prospectus.ProspectusApi
import com.intermarche.moninter.data.network.versioning.AppVersioningApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import dagger.Module
import dagger.Provides
import net.openid.appauth.AuthorizationService
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level.BODY
import okhttp3.logging.HttpLoggingInterceptor.Level.NONE
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Singleton

@Module
class NetworkModule {
    companion object {
        const val CONNECTION_TIMEOUT = 5L
        const val READ_TIMEOUT = 5L
    }

    @Provides
    @Singleton
    fun provideHttpCache(application: Application): Cache {
        val cacheSize = 10 * 1024 * 1024
        return Cache(application.cacheDir, cacheSize.toLong())
    }

    @Provides
    fun provideTokenProvider(onlinePreferences: OnlinePreferences, authStateManager: AuthStateManager, authorizationService: AuthorizationService): TokenProvider {
        return if (LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)) {
            ItmConnectTokenProvider(authStateManager, authorizationService)
        } else {
            OldAuthenticationTokenProvider(onlinePreferences)
        }
    }

    @Provides
    @Singleton
    fun provideItmInterceptor(tokenProvider: TokenProvider) =
            ItmInterceptor(tokenProvider, ItmInterceptor.Config(BuildConfig.PLATFORM_ID, BuildConfig.VERSION_NAME))

    @Provides
    @Singleton
    fun provideOkHttpClient(cache: Cache, itmInterceptor: ItmInterceptor): OkHttpClient {
        return Builder()
                .connectTimeout(CONNECTION_TIMEOUT, SECONDS)
                .readTimeout(READ_TIMEOUT, SECONDS)
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                })
                .addInterceptor(itmInterceptor)
                .cache(cache)
                .build()
    }

    @Provides
    @Singleton
    fun provideGsonConverterFactory(gson: Gson): GsonConverterFactory {
        return GsonConverterFactory.create(gson)
    }

    private fun buildRetrofit(okHttpClient: OkHttpClient, baseUrl: String, gsonConverterFactory: GsonConverterFactory): Retrofit {
        return Retrofit.Builder()
                .addConverterFactory(gsonConverterFactory)
                .baseUrl(baseUrl)
                .addCallAdapterFactory(RxJava2ErrorHandlingCallAdapterFactory.create())
                .client(okHttpClient)
                .build()
    }

    @Provides
    @Singleton
    fun provideSignInApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): SignInApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.SIGNIN_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(SignInApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): AccountApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.ACCOUNT_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(AccountApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): ProductSearchApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.PRODUCT_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(ProductSearchApi::class.java)
    }

    @Provides
    @Singleton
    fun provideStoreApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): StoreApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.STORE_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(StoreApi::class.java)
    }

    @Provides
    @Singleton
    fun provideShoppingCartApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): ShoppingCartApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.SHOPPING_CART_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(ShoppingCartApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCheckoutApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): CheckoutApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.CHECKOUT_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(CheckoutApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductCategoryApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): ProductCategoryApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.PRODUCT_CATEGORY_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(ProductCategoryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLoyaltyApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): LoyaltyApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.LOYALTY_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(LoyaltyApi::class.java)

    }

    @Provides
    @Singleton
    fun provideAppVersioningApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): AppVersioningApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.APP_VERSION_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(AppVersioningApi::class.java)

    }

    @Provides
    @Singleton
    fun provideProspectusApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): ProspectusApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.APP_PROSPECTUS_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(ProspectusApi::class.java)

    }

    @Provides
    @Singleton
    fun provideOrdersPlacedApi(okHttpClient: OkHttpClient, gsonConverterFactory: GsonConverterFactory): OrdersPlacedApi {
        return buildRetrofit(okHttpClient = okHttpClient,
                             baseUrl = BuildConfig.ORDERS_PLACED_API_BASE_URL,
                             gsonConverterFactory = gsonConverterFactory).create(OrdersPlacedApi::class.java)

    }
}
