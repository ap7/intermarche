package com.intermarche.moninter.data.network

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.ItmInterceptor.Config
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import okhttp3.Interceptor.Chain
import okhttp3.OkHttpClient
import okhttp3.Protocol.HTTP_2
import okhttp3.Request
import okhttp3.Response
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class ItmInterceptorTest {

    private lateinit var mockServer: MockServer
    private lateinit var okHttpClient: OkHttpClient
    private lateinit var appVersion: String
    private lateinit var platformId: String

    private lateinit var itmInterceptor: ItmInterceptor
    @Mock private lateinit var tokenProvider: ItmInterceptor.TokenProvider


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

        given(tokenProvider.getAccessToken()).willAnswer { "fakeAccessToken" }
        val mockAuthProfile = AuthProfile("fakeAccessToken", "fakeAccountId")

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertEquals("Bearer ${mockAuthProfile.accessToken}", request.getHeader("Authorization"))
    }

    @Test
    fun should_not_add_header_authorization_to_request_when_not_logged() {

        okHttpClient.newCall(Request.Builder().url(mockServer.baseUrl).build()).execute()

        val request = mockServer.takeRequest()
        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun should_retry_with_new_token_when_API_call_received_401() {
        // Given
        val tokenProvider: TokenProvider = mock()
        val config = ItmInterceptor.Config("platformId", "appVersion")
        val interceptor = ItmInterceptor(tokenProvider, config)
        val chain: Chain = mock()
        val request = Request.Builder().url("http://any.com").build()
        val response401 = Response.Builder().code(401).request(request).protocol(HTTP_2).message("").build()
        val response200 = Response.Builder().code(200).request(request).protocol(HTTP_2).message("").build()

        given(tokenProvider.getAccessToken(eq(false))).willReturn("token1")
        given(tokenProvider.getAccessToken(eq(true))).willReturn("token2")
        given(chain.request()).willReturn(request)
        given(chain.proceed(argThat { it.url() != null && it.header("Authorization") == "Bearer token1" })).willReturn(response401)
        given(chain.proceed(argThat { it.header("Authorization") == "Bearer token2" })).willReturn(response200)

        // When
        val finalResponse = interceptor.intercept(chain)

        // Then
        assertThat(finalResponse).isEqualTo(response200)
        verify(chain, twice()).proceed(any())
    }

    @Test
    fun should_not_retry_with_new_token_after_401_when_token_did_not_change() {
        // Given
        val tokenProvider: TokenProvider = mock()
        val config = ItmInterceptor.Config("platformId", "appVersion")
        val interceptor = ItmInterceptor(tokenProvider, config)
        val chain: Chain = mock()
        val request = Request.Builder().url("http://any.com").build()
        val response401 = Response.Builder().code(401).request(request).protocol(HTTP_2).message("").build()

        given(tokenProvider.getAccessToken(any())).willReturn("token1") // Whatever happens, token will always be the same
        given(chain.request()).willReturn(request)
        given(chain.proceed(argThat { it.header("Authorization") == "Bearer token1" })).willReturn(response401)

        // When
        val finalResponse = interceptor.intercept(chain)

        // Then
        assertThat(finalResponse).isEqualTo(response401)
        verify(chain, once()).proceed(any())
    }
}

