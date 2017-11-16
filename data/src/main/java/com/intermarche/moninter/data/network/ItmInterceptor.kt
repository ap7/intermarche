package com.intermarche.moninter.data.network

import com.intermarche.moninter.domain.OnlinePreferences
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response


class ItmInterceptor(private val onlinePreferences: OnlinePreferences, private val config: Config) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val ongoingRequest = chain.request()
                .newBuilder()
                .apply {
                    addHeader("X-Red-Device", config.platformId)
                    addHeader("X-Red-Version", config.appVersion)
                    if (onlinePreferences.containsAuthProfile()) {
                        addHeader("Authorization", "Bearer ${onlinePreferences.getAuthProfile()!!.accessToken}")
                    }
                }
        return chain.proceed(ongoingRequest.build())
    }

    data class Config(val platformId: String, val appVersion: String)
}

