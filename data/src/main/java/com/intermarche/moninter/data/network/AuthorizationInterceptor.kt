package com.intermarche.moninter.data.network

import com.intermarche.moninter.domain.OnlinePreferences
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response


class AuthorizationInterceptor(private val onlinePreferences: OnlinePreferences) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val ongoing = chain.request().newBuilder()
        if (onlinePreferences.containsAuthProfile())
            ongoing.addHeader("Authorization", "Bearer ${onlinePreferences.getAuthProfile()!!.accessToken}")
        return chain.proceed(ongoing.build())
    }
}