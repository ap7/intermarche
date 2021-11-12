package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.utils.MockServer
import io.reactivex.observers.TestObserver
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

class ProspectusApiTest {

    @Rule @JvmField val mockServer = MockServer()
    private lateinit var data: Data
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ProspectusApi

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
    fun should_parse_response() {
        // Given
        mockServer.setDispatcher { request ->
            createDefaultMockResponse(
                request = request,
                fileName = "prospectus_list_response.json",
                pathMatcher = "/services/1ecfe476d4d17baf30175f1d0647b3e3ec824672/catalog_shop/"
            )
        }
        val observer = TestObserver<Response<HomeProspectusResponseJson>>()
        // When
        api.getProspectuses("2").subscribe(observer)
        // Then
        observer.assertValueCount(1)
            .assertValue { response ->
                response.body() == HomeProspectusResponseJson(
                    200,
                    "API_KEY_OK",
                    listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3)
                )
            }
            .assertComplete()
            .assertNoErrors()
    }
}
