package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkProductSearchRepositoryTest {
    private lateinit var api: ProductSearchApi
    private lateinit var repository: NetworkProductSearchRepository
    private lateinit var data: Data

    @Before
    fun before() {
        api = mock()
        repository = NetworkProductSearchRepository(api, mock(), mock())
        data = Data()
    }

    @Test
    fun should_search_product() {
        // Given
        given(api.search(any(), any())).willReturn(Single.create<ProductsSearchResponseJson> { emitter -> emitter.onSuccess(data.json.response) })
        // Then
        repository.searchProduct("1", data.domain.query)
                .test()
                .assertValue(data.domain.productList)
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_get_usual_products() {
        // Given
        given(api.usualProducts(any())).willReturn(Single.create<List<ProductJson>> { emitter -> emitter.onSuccess(data.json.usualProductsResponse) })
        // Then
        repository.usualProducts("accountId", store = Optional())
                .test()
                .assertValue(data.domain.usualProductList)
                .assertNoErrors()
                .assertComplete()
    }
}
