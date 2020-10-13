package com.intermarche.moninter.data.network

import okhttp3.*
import okhttp3.Interceptor.Chain
import timber.log.Timber


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config) : Interceptor {

    companion object {
        const val PLATFORM_HEADER = "X-Red-Device"
        const val VERSION_HEADER = "X-Red-Version"
        const val TRACE_ID = "X-Red-TraceId"
        const val ERROR = "X-Red-Error"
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
        if (!tokenProvider.isUserConnected() || !baseRequest.isTokenRequired()) {
            return chain.proceed(addHeaders(baseRequest, null))
        }

        var firstToken = tokenProvider.getAccessToken()

        if (tokenProvider.needRefresh) {
            firstToken = blockRefresh(false)
            if (firstToken == null) {
                Timber.e("Fake Response")
                return Response.Builder()
                        .addHeader("content-type", "text")
                        .body(ResponseBody.create(MediaType.parse("text"), "test"))
                        .message("")
                        .code(500)
                        .protocol(Protocol.HTTP_1_0)
                        .request(chain.request())
                        .build()
            }
        }

        val ongoingRequest = addHeaders(baseRequest, firstToken)

        // Invoke the chain with this token
        val firstResponse = chain.proceed(ongoingRequest)
        if (firstResponse.code() !in CODES_NEEDING_REAUTH || shouldReturnResponse) {
            shouldReturnResponse = false
            return firstResponse
        }
        val traceId = firstResponse.header(TRACE_ID)
        val newToken = blockRefreshAfterUnauthorizedError(firstToken = firstToken, traceId = traceId)
        return newToken?.let {
            val newRequest = addHeaders(baseRequest, newToken)
            chain.proceed(newRequest)
        } ?: firstResponse
    }

    @Synchronized
    private fun blockRefreshAfterUnauthorizedError(firstToken: String?, traceId: String? = null): String? {
        val currentToken = tokenProvider.getAccessToken()
        return if (currentToken != null && firstToken == currentToken) {
            //refresh Token
            blockRefresh(true, traceId)
        } else currentToken
    }

    @Synchronized
    private fun blockRefresh(forceRefresh: Boolean, traceId: String? = null): String? {
        if (!isRefreshing) {
            isRefreshing = true
            tokenProvider.refreshToken(forceRefresh = forceRefresh, traceId = traceId)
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

    abstract class TokenProvider(val needReLoggingListener: ((String?, Exception?) -> Unit)?) {
        val numberRetryFail = 2
        var needRefresh: Boolean = false
        var onEndRefresh: (() -> Unit)? = null
        abstract fun refreshToken(forceRefresh: Boolean, traceId: String? = null)
        abstract fun getAccessToken(): String?
        abstract fun isUserConnected(): Boolean
    }
}



val PATHS_REQUIRED_TOKEN = listOf("produits/v2/pdvs","animations-commerciales", "bonachat", "cartefidelite", "codereduction", "commandes", "consommateur", "data-layer", "gestiondecompte", "produits/v2/consommateurs", "relation-client/v1/client", "tunnelachat", "panier", "prochains-creneaux", "byKeywordAndCategory", "payment")

fun Request.isTokenRequired(): Boolean {
    return PATHS_REQUIRED_TOKEN.any {
        this.url().toString().contains(it)
    }
}
