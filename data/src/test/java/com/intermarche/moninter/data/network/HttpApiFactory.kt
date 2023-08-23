package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.domain.utils.buildGson
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level.BODY
import okhttp3.logging.HttpLoggingInterceptor.Level.NONE
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit.SECONDS

class HttpApiFactory(baseUrl: String) {

    companion object {
        const val CONNECTION_TIMEOUT = 10L
        const val READ_TIMEOUT = 10L
    }

    private object HttpClient {
        val client: OkHttpClient = Builder()
            .connectTimeout(CONNECTION_TIMEOUT, SECONDS)
            .readTimeout(READ_TIMEOUT, SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) BODY else NONE
                },
            )
            .build()
    }

    private object HttpApiCache {
        private val serviceCache = hashMapOf<Any, Any?>()

        fun <T> getService(service: Class<T>): T? = serviceCache[service] as? T
        fun <T> putService(key: Class<T>, service: T): T = serviceCache.put(key, service) as T
        fun clear() = serviceCache.clear()
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .client(HttpClient.client)
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create(buildGson()))
        .addCallAdapterFactory(RxJava2ErrorHandlingCallAdapterFactory.create())
        .build()

    fun <T> createHttpAPi(service: Class<T>): T {
        return HttpApiCache.getService(service) ?: retrofit.create(service)
            .apply { HttpApiCache.putService(service, this) }
    }

    fun clearCache() = HttpApiCache.clear()

    inline fun <reified T> createHttpAPi(): T {
        return createHttpAPi(T::class.java)
    }
}
