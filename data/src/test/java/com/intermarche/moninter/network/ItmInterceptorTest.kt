package com.intermarche.moninter.network

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.local.config.TokenProvider
import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.ItmInterceptor.Config
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.MockServer
import com.intermarche.moninter.utils.given
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class ItmInterceptorTest {

    private lateinit var mockServer: MockServer
    private lateinit var okHttpClient: OkHttpClient
    private lateinit var appVersion: String
    private lateinit var platformId: String

    lateinit var itmInterceptor: ItmInterceptor
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var authStateManager: AuthStateManager
    lateinit var tokenProvider: TokenProvider

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        appVersion = "v1"
        platformId = "platformId"
        itmInterceptor = ItmInterceptor(tokenProvider, Config(platformId, appVersion))

        okHttpClient = OkHttpClient()
                .newBuilder()
                .addInterceptor(itmInterceptor)
                .build()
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

        given(onlinePreferences.containsAuthProfile()).willAnswer { true }
        val mockAuthProfile = AuthProfile("fakeAccessToken", "fakeAccountId")
        given(onlinePreferences.getAuthProfile()).willAnswer { mockAuthProfile }

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals("Bearer ${mockAuthProfile.accessToken}", request.getHeader("Authorization"))
    }

    @Test
    fun should_not_add_header_authorization_to_request_when_not_logged() {

        given(onlinePreferences.containsAuthProfile()).willAnswer { false }

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertNull(request.getHeader("Authorization"))
    }
}

