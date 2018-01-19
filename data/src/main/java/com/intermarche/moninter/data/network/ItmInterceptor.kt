package com.intermarche.moninter.data.network

import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response
import timber.log.Timber
import java.util.concurrent.CountDownLatch


class ItmInterceptor(private val tokenProvider: TokenProvider,
                     private val config: Config,
                     private val authConfig: AppAuthConfig) : Interceptor {

    lateinit var startSignal: CountDownLatch

    override fun intercept(chain: Chain): Response {
        startSignal = CountDownLatch(1)
        val ongoingRequest = chain.request()
                .newBuilder()
                .apply {
                    addHeader("X-Red-Device", config.platformId)
                    addHeader("X-Red-Version", config.appVersion)

                    handleTokenFreshness(startSignal)
                    startSignal.await()
                    tokenProvider.getAccessToken()?.let {
                        addHeader("Authorization", "Bearer $it")
                    }
                }
        return chain.proceed(ongoingRequest.build())
    }

    private fun handleTokenFreshness(startSignal: CountDownLatch) {
        if (authConfig.authStateManager.currentState.needsTokenRefresh) {
            Timber.d("Need refresh token")
            authConfig.authStateManager.currentState.performActionWithFreshTokens(authConfig.authorizationService) { accessToken, idToken, authException ->
                startSignal.countDown()
            }
        } else {
            Timber.d("Don't need refresh token")
            startSignal.countDown()
        }
    }

    data class Config(val platformId: String, val appVersion: String)

    interface TokenProvider {
        fun getAccessToken(): String?
    }
}
