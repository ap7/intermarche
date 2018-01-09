package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

class AppVersioningApiTest {

    @Rule @JvmField val mockServer = MockServer()
    private lateinit var data: Data
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: AppVersioningApi

    @Before
    fun before() {
        data = Data()
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_synchronize_response() {
        // Given
        mockServer.setDispatcher { request -> dispatchSynchronize(request, "versioning.json") }
        val observer = TestObserver<Response<VersionResponseJson>>()
        // When
        api.getInfos("version").subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertValue { response -> response.body()!!.application == data.json.optionalUpdate }
        observer.assertComplete()
    }

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String) = when {
        request.path.startsWith("/mobileversions/") -> {
            AppVersioningApiTest::class.java.classLoader.getResourceAsStream(fileName).use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        else -> MockResponse().setResponseCode(404)
    }
}
