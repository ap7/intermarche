package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.network.ItmInterceptor.Config
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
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

@RunWith(MockitoJUnitRunner.Silent::class)
class ItmInterceptorTest {

    private lateinit var mockServer: MockServer
    private lateinit var okHttpClient: OkHttpClient
    private lateinit var appVersion: String
    private lateinit var platformId: String

    private lateinit var itmInterceptor: ItmInterceptor

    @Mock
    private lateinit var tokenProvider: ItmInterceptor.TokenProvider

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        appVersion = "v1"
        platformId = "platformId"
        itmInterceptor =
            ItmInterceptor(
                tokenProvider = tokenProvider,
                config = Config(platformId, appVersion),
                reporter = mock(),
                onlinePreferences = onlinePreferences,
                uniqueIdGenerator = mock(),
                authorizationDomain = mockServer.baseUrl
            )
        given(tokenProvider.isAuthorized()).willAnswer { true }
        given(onlinePreferences.containsAccount()).willAnswer { true }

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
        given(tokenProvider.getRefreshToken(any(), any(), any())).willReturn("token")

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals(platformId, request.getHeader("X-Red-Device"))
    }

    @Test
    fun should_add_header_app_version_to_request() {
        given(tokenProvider.getRefreshToken(any(), any(), any())).willReturn("token")

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals(appVersion, request.getHeader("X-Red-Version"))
    }

    @Test
    fun should_add_header_authorization_to_request() {
        given(tokenProvider.getRefreshToken(any(), any(), any())).willAnswer { "fakeAccessToken" }
        val mockAuthProfile = AuthProfile("fakeAccessToken", "fakeAccountId")
        val baseRequest = Request.Builder().url("${mockServer.baseUrl}/bonachat").build()
        okHttpClient.newCall(baseRequest).execute()

        val request = mockServer.takeRequest()

        assertEquals("Bearer ${mockAuthProfile.accessToken}", request.getHeader("Authorization"))
    }

    @Test
    fun should_not_add_header_authorization_to_request_when_not_logged() {
        given(tokenProvider.isAuthorized()).willAnswer { false }
        given(onlinePreferences.containsAccount()).willAnswer { false }

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertNull(request.getHeader("Authorization"))
    }
}
