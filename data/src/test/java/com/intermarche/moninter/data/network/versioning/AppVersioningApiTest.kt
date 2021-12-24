package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.utils.MockServer
import io.reactivex.observers.TestObserver
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppVersioningApiTest {

    @Rule
    @JvmField
    val mockServer = MockServer()
    private lateinit var data: Data
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: AppVersioningApi

    @Before
    fun before() {
        data = Data()
        httpApiFactory = HttpApiFactory(mockServer.appversioningBaseUrl)
        api = httpApiFactory.createHttpAPi()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_synchronize_response() {
        // Given
        mockServer.setDispatcher { request ->
            createDefaultMockResponse(
                request = request,
                fileName = "versioning.json",
                pathMatcher = "/mobileversions/"
            )
        }
        val observer = TestObserver<VersionResponseJson>()
        // When
        api.getInfos("version").subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertValue { response -> response.application == data.json.optionalUpdate }
        observer.assertComplete()
    }
}
