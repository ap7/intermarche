package com.intermarche.moninter.data.network

import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Request
import okhttp3.Response
import timber.log.Timber


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config) : Interceptor {

    companion object {
        const val PLATFORM_HEADER = "X-Red-Device"
        const val VERSION_HEADER = "X-Red-Version"
        val CODES_NEEDING_REAUTH = arrayOf(401, 403)
        const val MAX_TIME_BLOCKING = 3000
    }

    var shouldReturnResponse = false

    init {
        tokenProvider.onEndRefresh = {
            Timber.e("onEnd refresh")
            if (isRefreshing) {
                isRefreshing = false
            }
        }
    }

    var isRefreshing = false
    override fun intercept(chain: Chain): Response {
        val baseRequest = chain.request()
        // Get a first token from token provider
        var firstToken = tokenProvider.getAccessToken()

        if (tokenProvider.needRefresh) {
            firstToken = blockRefresh()
        }

        val ongoingRequest = addHeaders(baseRequest, firstToken)

        // Invoke the chain with this token
        val firstResponse = chain.proceed(ongoingRequest)
        if (firstResponse.code() !in CODES_NEEDING_REAUTH || shouldReturnResponse) {
            shouldReturnResponse = false
            return firstResponse
        }
        blockRefresh()

        val newToken = tokenProvider.getAccessToken()
        val newRequest = addHeaders(baseRequest, newToken)
        return chain.proceed(newRequest)
    }

    private fun blockRefresh(): String? {
        if (!isRefreshing) {
            tokenProvider.refreshToken()
            isRefreshing = true
        }
        val startTime = System.currentTimeMillis()
        var diffTime = System.currentTimeMillis() - startTime
        while (isRefreshing && diffTime < MAX_TIME_BLOCKING) {
            diffTime = System.currentTimeMillis() - startTime
        }
        return tokenProvider.getAccessToken()
    }

    private fun addHeaders(request: Request, accessToken: String?): Request =
            request.newBuilder()
                    .apply {
                        if (request.header(PLATFORM_HEADER) == null) addHeader(PLATFORM_HEADER, config.platformId)
                        addHeader(VERSION_HEADER, config.appVersion)
                        accessToken?.let {
                            addHeader("Authorization", "Bearer $it")
                        }
                    }.build()

    data class Config(val platformId: String, val appVersion: String)

    abstract class TokenProvider(val needReLoggingListener: (() -> Unit)?) {
        val numberRetryFail = 3
        var needRefresh: Boolean = false
        var onEndRefresh: (() -> Unit)? = null
        abstract fun refreshToken()
        abstract fun getAccessToken(): String?
    }
}


