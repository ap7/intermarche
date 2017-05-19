package com.intermarche.moninter.network

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.MockServer
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Call
import retrofit2.http.GET
import java.net.SocketTimeoutException

class HttpApiFactoryTest {

    interface TestService {
        @GET("query") fun query(): Call<String>
    }

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

    @Test
    fun should_create_service_instance() {
        val testService = httpApiFactory.createHttpAPi<TestService>()
        Truth.assertThat(testService).isNotNull()
    }

    @Test
    fun should_cache_service_instance() {
        val testService1 = httpApiFactory.createHttpAPi<TestService>()
        val testService2 = httpApiFactory.createHttpAPi<TestService>()
        Truth.assertThat(testService1).isSameAs(testService2)
    }

    @Test(expected = SocketTimeoutException::class)
    fun should_timeout_after_configured_seconds() {
        mockServer.setDispatcher {
            Thread.sleep(HttpApiFactory.READ_TIMEOUT + 1)
            MockResponse().setResponseCode(200).setBody("success")
        }
        httpApiFactory.createHttpAPi<TestService>().query().execute()
    }
}