package com.intermarche.moninter.data.network

import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config) : Interceptor {

    companion object {
        const val PLATFORM_HEADER = "X-Red-Device"
        const val VERSION_HEADER = "X-Red-Version"
    }

    override fun intercept(chain: Chain): Response {
        val ongoingRequestBuilder = chain.request().let { request ->
            request.newBuilder()
                    .apply {
                        if (request.header(PLATFORM_HEADER) == null) addHeader(PLATFORM_HEADER, config.platformId)
                        addHeader(VERSION_HEADER, config.appVersion)

                        tokenProvider.getAccessToken()?.let {
                            addHeader("Authorization", "Bearer $it")
                        }
                    }
        }

        return chain.proceed(ongoingRequestBuilder.build())
    }

    data class Config(val platformId: String, val appVersion: String)

    interface TokenProvider {
        fun getAccessToken(): String?
    }
}
