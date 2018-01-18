package com.intermarche.moninter.data.store.prospectus

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.store.prospectus.ProspectusApi
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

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
        mockServer.setDispatcher { request -> dispatchSynchronize(request, "prospectus_list_response.json") }
        val observer = TestObserver<ProspectusResponseJson>()
        // When
        api.getProspectuses(2).subscribe(observer)
        // Then
        observer.assertValueCount(1)
                .assertValue { response ->
                    response == ProspectusResponseJson(
                            200,
                            "API_KEY_OK",
                            listOf(data.json.prospectus1, data.json.prospectus2, data.json.prospectus3))
                }
                .assertComplete()
                .assertNoErrors()
    }

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String) = when {
        request.path.startsWith("/services/1ecfe476d4d17baf30175f1d0647b3e3ec824672/catalog_shop/") -> {
            ProspectusApiTest::class.java.classLoader.getResourceAsStream(fileName).use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        else -> MockResponse().setResponseCode(404)
    }
}
