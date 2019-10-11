package com.intermarche.moninter.data.network

import com.intermarche.moninter.domain.NeedReLoggingException
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationService
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Future
import java.util.concurrent.FutureTask


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config) : Interceptor {

    companion object {
        const val PLATFORM_HEADER = "X-Red-Device"
        const val VERSION_HEADER = "X-Red-Version"
        val CODES_NEEDING_REAUTH = arrayOf(401, 403)

    }

    override fun intercept(chain: Chain): Response {
        val baseRequest = chain.request()
        // Get a first token from token provider
        val firstToken = tokenProvider.getAccessToken()
        val ongoingRequest = addHeaders(baseRequest, firstToken)

        // Invoke the chain with this token
        val firstResponse = chain.proceed(ongoingRequest)
        if (firstResponse.code() !in CODES_NEEDING_REAUTH) {
            return firstResponse
        } // Success or errors unrelated to Authentication issues
        // Manage 401, try a new call with a new token (because token may have been invalidated for other reasons)
        val newToken = tokenProvider.getAccessToken(forceNewToken = true)

        if (newToken == firstToken) return firstResponse // Response may not change, proceed to a new call is useless

        val newRequest = addHeaders(baseRequest, newToken)
        return chain.proceed(newRequest)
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
        abstract fun getAccessToken(forceNewToken: Boolean = false): String?
    }
}
