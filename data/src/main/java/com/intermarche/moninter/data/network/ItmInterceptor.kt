package com.intermarche.moninter.data.network

import androidx.annotation.Keep
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.product.Tracking
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import okhttp3.Headers
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.net.HttpURLConnection

@SuppressWarnings("LongParameterList")
class ItmInterceptor(
    private val tokenProvider: TokenProvider,
    private val config: Config,
    private val reporter: ExceptionReporter,
    private val onlinePreferences: OnlinePreferences,
    private val uniqueIdGenerator: UniqueIdGenerator,
    private val authorizationDomain: String,
    private val partnerTrackingProvider: PartnerTrackingContextCollector,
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
    }

    var trackingHeader: Tracking? = null
    var shouldReturnResponse = false

    @Suppress("ReturnCount")
    override fun intercept(chain: Chain): Response {
        val baseRequest = chain.request()
        // Get a first token from token provider
        val isApiAuthNotRequired = !baseRequest.url.toString().contains(
            authorizationDomain,
            true,
        )
        if (isApiAuthNotRequired || !(tokenProvider.isAuthorized() || onlinePreferences.containsAccount())) {
            return chain.proceed(addHeaders(baseRequest, null))
        }

        val firstToken = tokenProvider.getRefreshToken(
            forceRefresh = false,
            rcId = onlinePreferences.getAuthProfile()?.accountId,
        )
        if (firstToken == null) {
            reporter.reportException(
                ITMConnectAccessTokenIsNull(
                    "rcId:${
                        onlinePreferences.getAuthProfile()?.accountId
                    } api:${chain.request().url}",
                ),
            )
            if (tokenProvider.hasInvalidTokens()) {
                tokenProvider.signOut()
            }
            return Response.Builder()
                .addHeader("content-type", "text")
                .body("test".toResponseBody("text".toMediaTypeOrNull()))
                .message("")
                .code(HttpURLConnection.HTTP_INTERNAL_ERROR)
                .protocol(Protocol.HTTP_1_0)
                .request(chain.request())
                .build()
        }

        val ongoingRequest = addHeaders(baseRequest, firstToken)

        // Invoke the chain with this token
        val firstResponse = chain.proceed(ongoingRequest)
        if (firstResponse.code !in CODES_NEEDING_REAUTH || shouldReturnResponse) {
            shouldReturnResponse = false
            return firstResponse
        }

        val traceId = firstResponse.header(TRACE_ID)
        logServiceUnauthorizedError(
            traceId,
            firstToken,
            ongoingRequest.url,
            firstResponse.code,
            firstResponse.headers,
        )
        val newToken = tokenProvider.getRefreshToken(
            forceRefresh = true,
            traceId = traceId,
            rcId = onlinePreferences.getAuthProfile()?.accountId,
        )
        return newToken?.let {
            val newRequest = addHeaders(baseRequest, newToken)
            chain.proceed(newRequest)
        } ?: firstResponse
    }

    private fun logServiceUnauthorizedError(
        traceId: String?,
        firstToken: String,
        url: HttpUrl,
        code: Int,
        headers: Headers,
    ) {
        runCatching {
            val eventTime =
                ZonedDateTime.now(ZONE_ID_PARIS).format(DateTimeFormatter.ISO_ZONED_DATE_TIME)
            val logMessage =
                "UnauthorizedError: date: $eventTime |traceId: $traceId| code: $code |" +
                    " url: $url | headers:${headers.toMultimap()} | token: $firstToken "
            reporter.reportException(ITMServiceUnauthorizedError(logMessage))
        }
    }

    private fun addHeaders(request: Request, accessToken: String?): Request =
        request.newBuilder()
            .apply {
                if (request.header(PLATFORM_HEADER) == null) {
                    addHeader(
                        PLATFORM_HEADER,
                        config.platformId,
                    )
                }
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
                partnerTrackingProvider.retrieveTrackingValues()
                    .forEach {
                        addHeader(it.key, it.value)
                    }
            }.build()

    data class Config(val platformId: String, val appVersion: String)

    abstract class TokenProvider {
        companion object {
            const val MAX_RETRY_FAIL = 2
        }

        abstract fun getRefreshToken(
            forceRefresh: Boolean,
            traceId: String? = null,
            rcId: String? = null,
        ): String?

        abstract fun isAuthorized(): Boolean

        abstract fun hasInvalidTokens(): Boolean

        abstract fun signOut()
    }
}

@Keep
class ITMConnectAccessTokenIsNull(message: String) : Throwable(message)

@Keep
class ITMServiceUnauthorizedError(message: String) : Throwable(message)
