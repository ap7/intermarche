package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ProductCategoryApiTest {

    private lateinit var data: Data
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: ProductCategoryApi

    @Before
    fun before() {
        data = Data()
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi<ProductCategoryApi>()
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_synchronize_response() {
        // Given
        mockServer.setDispatcher { request -> dispatchSynchronize(request, "product_category_response.json") }
        val observer = TestObserver<Response<ProductCategoryResponseJson>>()
        // When
        api.categories("hash", "pdv").subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertValue { response -> response.body() == data.json.response1 }
        observer.assertComplete()
    }

    private fun dispatchSynchronize(request: RecordedRequest, fileName: String) = when {
        request.path.startsWith("/arborescence-produit/v1/pdvs/pdv/categories") -> {
            ProductCategoryApiTest::class.java.classLoader?.getResourceAsStream(fileName).use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        else -> MockResponse().setResponseCode(404)
    }

    private fun readStringContentFile(fileName: String) = ProductCategoryApiTest::class.java.classLoader?.getResource(fileName)?.readText()
}