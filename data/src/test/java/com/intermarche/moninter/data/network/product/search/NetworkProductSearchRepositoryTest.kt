package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

class NetworkProductSearchRepositoryTest {
    private lateinit var api: ProductSearchApi
    private lateinit var repository: NetworkProductSearchRepository

    @Before
    fun before() {
        api = mock()
        repository = NetworkProductSearchRepository(api)
    }

    @Test
    fun should_search_product() {
        // Given
        given(api.search(any(), any())).willReturn(Single.create<ProductsSearchResponseJson> { emitter -> emitter.onSuccess(mock<ProductsSearchResponseJson>()) })
        // Then
        repository.searchProduct(mock())
                .test()
                .assertNoErrors()
                .assertComplete()
    }
}
