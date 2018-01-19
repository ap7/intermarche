package com.intermarche.moninter.network

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.AppAuthConfig
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.ItmInterceptor.Config
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.MockServer
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationService
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.eq
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class ItmInterceptorTest {

    private lateinit var mockServer: MockServer
    private lateinit var okHttpClient: OkHttpClient
    private lateinit var appVersion: String
    private lateinit var platformId: String

    lateinit var itmInterceptor: ItmInterceptor
    @Mock lateinit var tokenProvider: ItmInterceptor.TokenProvider
    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var authorizationService: AuthorizationService
    @Mock lateinit var currentState: AuthState



    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        appVersion = "v1"
        platformId = "platformId"
        itmInterceptor = ItmInterceptor(tokenProvider, Config(platformId, appVersion), AppAuthConfig(authStateManager, authorizationService))

        okHttpClient = OkHttpClient()
                .newBuilder()
                .addInterceptor(itmInterceptor)
                .build()

        BDDMockito.given(authStateManager.currentState).willReturn(currentState)
        BDDMockito.given(currentState.needsTokenRefresh).willReturn(false)
        BDDMockito.given(currentState.performActionWithFreshTokens(eq(authorizationService), any())).will { itmInterceptor.startSignal.countDown() }
    }

    @After
    fun after() {
        mockServer.stop()
    }

    @Test
    fun should_add_header_platform_id_to_request() {

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals(platformId, request.getHeader("X-Red-Device"))
    }

    @Test
    fun should_add_header_app_version_to_request() {

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals(appVersion, request.getHeader("X-Red-Version"))
    }

    @Test
    fun should_add_header_authorization_to_request() {

        given(tokenProvider.getAccessToken()).willAnswer{"fakeAccessToken"}
        val mockAuthProfile = AuthProfile("fakeAccessToken", "fakeAccountId")

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals("Bearer ${mockAuthProfile.accessToken}", request.getHeader("Authorization"))
        BDDMockito.verify(currentState, never()).performActionWithFreshTokens(eq(authorizationService), any())
    }

    @Test
    fun should_add_header_authorization_to_request_and_call_refresh_token() {

        given(tokenProvider.getAccessToken()).willAnswer{"fakeAccessToken"}
        given(currentState.needsTokenRefresh).willReturn(true)
        val mockAuthProfile = AuthProfile("fakeAccessToken", "fakeAccountId")

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals("Bearer ${mockAuthProfile.accessToken}", request.getHeader("Authorization"))
        BDDMockito.verify(currentState, once()).performActionWithFreshTokens(eq(authorizationService), any())
    }

    @Test
    fun should_not_add_header_authorization_to_request_when_not_logged() {

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertNull(request.getHeader("Authorization"))
    }
}

