package com.intermarche.moninter.data.network.versioning

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.utils.CoroutinesTestRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Ignore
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

    private val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Test
    @Ignore
    fun should_parse_synchronize_response() {
        runTest {
            // Given
            mockServer.setDispatcher { request ->
                createDefaultMockResponse(
                    request = request,
                    fileName = "versioning.json",
                    pathMatcher = "/mobileversions/",
                )
            }
            // When
            val infos = api.getInfos("version")
            // Then
            Truth.assertThat(infos?.application).isEqualTo(data.json.optionalUpdate)
        }
    }
}
