package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createDefaultMockResponse
import com.intermarche.moninter.data.utils.MockServer
import io.reactivex.observers.TestObserver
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
        mockServer.setDispatcher { request ->
            createDefaultMockResponse(
                request = request,
                fileName = "product_category_response.json",
                pathMatcher = "/arborescence-produit/v2/pdvs/pdv/categories",
            )
        }
        val observer = TestObserver<Response<ProductCategoryResponseJson>>()
        // When
        api.categories("hash", "pdv").subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertValue { response -> response.body() == data.json.response1 }
        observer.assertComplete()
    }
}
