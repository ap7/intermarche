package com.intermarche.moninter.data.network

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.UnexpectedHttpException
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.http.GET

class HttpApiFactoryTest {

    interface TestService {
        @GET("query")
        fun query(): Single<String>
    }

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var mockPreferences: SharedPreferences

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        mockPreferences = mock<SharedPreferences>()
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

    @Test
    fun should_timeout_after_10_seconds() {
        mockServer.setDispatcher {
            Thread.sleep(11000)
            MockResponse().setResponseCode(200).setBody("success")
        }
        val observer = TestObserver<String>()
        httpApiFactory.createHttpAPi<TestService>().query().subscribe(observer)

        observer.assertError(NetworkUnavailableException::class.java)
    }

    @Test
    fun should_throw_business_exception_when_http_eror_500() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(500).setBody(
                """
                {
                  "reponse": {
                    "status" : "error",
                    "errorMessage" : "error.message.somerror"
                  },
                  "resultats" : []
                }
            """,
            )
        }
        val observer = TestObserver<String>()
        httpApiFactory.createHttpAPi<TestService>().query().subscribe(observer)
        observer.assertError(BusinessException::class.java)
        observer.assertError { error -> error.message == "(code 500:Unknown Error)" }
    }

    @Test
    fun should_throw_business_exception_with_formatted_code_when_http_error_500() {
        mockServer.setDispatcher {
            MockResponse()
                .setResponseCode(500)
                .setBody("{\"errors\":[{\"code\":\"ERROR_CODE\",\"message\":\"ERROR_MESSAGE\"}]}")
                .addHeader(ItmInterceptor.TRACE_ID, "TRACE_ID")
        }
        val observer = TestObserver<String>()
        httpApiFactory.createHttpAPi<TestService>().query().subscribe(observer)
        observer.assertError(BusinessException::class.java)
        observer.assertError { error -> error.message == "(code 500:ERROR_CODE:TRACE_ID)" }
    }

    @Test
    fun should_throw_bad_request_exception() {
        mockServer.setDispatcher { MockResponse().setResponseCode(400) }
        val observer = TestObserver<String>()
        httpApiFactory.createHttpAPi<TestService>().query().subscribe(observer)
        observer.assertError(BadRequestException::class.java)
    }

    @Test
    fun should_throw_service_unexpected_http_exception_when_http_error_not_handled() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(501).setBody(
                """
                {
                  "reponse": {
                    "status" : "error",
                    "errorMessage" : "error.message.somerror"
                  },
                  "resultats" : []
                }
            """,
            )
        }
        val observer = TestObserver<String>()
        httpApiFactory.createHttpAPi<TestService>().query().subscribe(observer)
        observer.assertError(UnexpectedHttpException::class.java)
    }
}
