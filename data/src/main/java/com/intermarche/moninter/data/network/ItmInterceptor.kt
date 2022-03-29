package com.intermarche.moninter.data.network

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.product.Tracking
import com.intermarche.moninter.tools.log.ExceptionReporter
import java.net.HttpURLConnection
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import timber.log.Timber

class ItmInterceptor(
    private val tokenProvider: TokenProvider,
    private val config: Config,
    private val reporter: ExceptionReporter,
    private val onlinePreferences: OnlinePreferences,
    private val uniqueIdGenerator: UniqueIdGenerator,
    private val authorizationDomain: String = BASE_AUTHORIZATION_DOMAIN
) : Interceptor {

    companion object {
        const val PLATFORM_HEADER = "X-Red-Device"
        const val VERSION_HEADER = "X-Red-Version"
        const val SESSION_ID_HEADER = "X-ITM-SESSION-ID"
        const val DEVICE_ID_HEADER = "X-ITM-DEVICE-FP"
        const val TRACE_ID = "X-Red-TraceId"
        const val TRACKING_TYPE = "X-ITM-TRACKING-TYPE"
        const val TRACKING_CODE = "X-ITM-TRACKING-CODE"
        const val ERROR = "X-Red-Error"

        val CODES_NEEDING_REAUTH = arrayOf(401, 403)
        const val MAX_TIME_BLOCKING = 3000
        private const val BASE_AUTHORIZATION_DOMAIN = "api.intermarche.com"
        private const val MIN_WAITING_TIME = 20L
    }

    var trackingHeader: Tracking? = null
    var shouldReturnResponse = false
    private var isRefreshing = AtomicBoolean(false)

    init {
        tokenProvider.onEndRefresh = {
            Timber.e("onEnd refresh")
            if (isRefreshing.get()) {
                isRefreshing.set(false)
            }
        }
    }

    @Suppress("ReturnCount")
    override fun intercept(chain: Chain): Response {
        val baseRequest = chain.request()
        // Get a first token from token provider
        val isApiAuthNotRequired = !baseRequest.url.toString().contains(
            authorizationDomain, true
        )
        if (isApiAuthNotRequired || !(tokenProvider.isAuthorized() || onlinePreferences.containsAccount())) {
            return chain.proceed(addHeaders(baseRequest, null))
        }

        var firstToken = tokenProvider.getFreshAccessTokenOrNull()

        if (firstToken == null) {
            firstToken = blockRefresh(false)
            if (firstToken == null) {
                reporter.reportException(
                    ITMConnectAccessTokenIsNull(
                        "rcId:${
                        onlinePreferences.getAuthProfile()?.accountId
                        } api:${chain.request().url}"
                    )
                )
                Timber.e("Fake Response")
                return Response.Builder()
                    .addHeader("content-type", "text")
                    .body("test".toResponseBody("text".toMediaTypeOrNull()))
                    .message("")
                    .code(HttpURLConnection.HTTP_INTERNAL_ERROR)
                    .protocol(Protocol.HTTP_1_0)
                    .request(chain.request())
                    .build()
            }
        }

        val ongoingRequest = addHeaders(baseRequest, firstToken)

        // Invoke the chain with this token
        val firstResponse = chain.proceed(ongoingRequest)
        if (firstResponse.code !in CODES_NEEDING_REAUTH || shouldReturnResponse) {
            shouldReturnResponse = false
            return firstResponse
        }
        val traceId = firstResponse.header(TRACE_ID)
        val newToken =
            blockRefreshAfterUnauthorizedError(firstToken = firstToken, traceId = traceId)
        return newToken?.let {
            val newRequest = addHeaders(baseRequest, newToken)
            chain.proceed(newRequest)
        } ?: firstResponse
    }

    @Synchronized
    private fun blockRefreshAfterUnauthorizedError(
        firstToken: String?,
        traceId: String? = null
    ): String? {
        val currentToken = tokenProvider.getFreshAccessTokenOrNull()
        return if (currentToken != null && firstToken == currentToken) {
            // refresh Token
            blockRefresh(true, traceId, onlinePreferences.getAuthProfile()?.accountId)
        } else currentToken
    }

    @Synchronized
    private fun blockRefresh(
        forceRefresh: Boolean,
        traceId: String? = null,
        rcId: String? = null
    ): String? {
        if (!isRefreshing.get()) {
            isRefreshing.set(true)
            tokenProvider.refreshToken(forceRefresh = forceRefresh, traceId = traceId, rcId = rcId)
        }
        val startTime = System.currentTimeMillis()
        var diffTime = System.currentTimeMillis() - startTime
        while (isRefreshing.get() && diffTime < MAX_TIME_BLOCKING) {
            runBlocking {
                delay(MIN_WAITING_TIME)
            }
            diffTime = System.currentTimeMillis() - startTime
        }
        return tokenProvider.getFreshAccessTokenOrNull()
    }

    private fun addHeaders(request: Request, accessToken: String?): Request =
        request.newBuilder()
            .apply {
                if (request.header(PLATFORM_HEADER) == null) addHeader(
                    PLATFORM_HEADER,
                    config.platformId
                )
                addHeader(VERSION_HEADER, config.appVersion)
                uniqueIdGenerator.getSessionId()?.let {
                    addHeader(SESSION_ID_HEADER, it)
                }
                uniqueIdGenerator.deviceIdentifier?.let {
                    addHeader(DEVICE_ID_HEADER, it)
                }
                trackingHeader?.let {
                    addHeader(TRACKING_CODE, it.code)
                    addHeader(TRACKING_TYPE, it.type)
                    trackingHeader = null
                }
                accessToken?.let {
                    addHeader("Authorization", "Bearer $it")
                }
            }.build()

    data class Config(val platformId: String, val appVersion: String)

    abstract class TokenProvider {
        companion object {
            const val MAX_RETRY_FAIL = 2
        }

        var onEndRefresh: (() -> Unit)? = null
        abstract fun signOut()
        abstract fun refreshToken(
            forceRefresh: Boolean,
            traceId: String? = null,
            rcId: String? = null
        )

        abstract fun getFreshAccessTokenOrNull(): String?
        abstract fun isAuthorized(): Boolean
    }
}

class ITMConnectAccessTokenIsNull(message: String) : Throwable(message)
