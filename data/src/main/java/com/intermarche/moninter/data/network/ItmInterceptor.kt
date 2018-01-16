package com.intermarche.moninter.data.network

import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response
import timber.log.Timber


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val ongoingRequest = chain.request()
                .newBuilder()
                .apply {
                    addHeader("X-Red-Device", config.platformId)
                    addHeader("X-Red-Version", config.appVersion)
                    tokenProvider.getAccessToken()?.let {
                        Timber.e("Authorization: Bearer $it" )
                        addHeader("Authorization", "Bearer $it")
                    }
                }
        return chain.proceed(ongoingRequest.build())
    }

    data class Config(val platformId: String, val appVersion: String)

    interface TokenProvider {
        fun getAccessToken(): String?
    }
}
