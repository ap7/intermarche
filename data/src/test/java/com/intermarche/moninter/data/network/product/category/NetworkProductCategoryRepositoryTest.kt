package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.NotModifiedException
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import okhttp3.Headers
import okhttp3.Protocol
import okhttp3.Request
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.isNull
import retrofit2.Response

class NetworkProductCategoryRepositoryTest {
    private lateinit var api: ProductCategoryApi
    private lateinit var cache: Cache<RawProductCategories>
    private lateinit var repository: NetworkProductCategoryRepository

    @Before
    fun before() {
        api = mock()
        cache = mock()
        repository = NetworkProductCategoryRepository(api, cache)
    }

    @Test
    fun should_get_categories() {
        // Given
        val response = Response.success<ProductCategoryResponseJson>(
            ProductCategoryResponseJson(listOf()),
            Headers.Builder().add("etag", "").build(),
        )
        given(
            api.categories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(
            Single.create<Response<ProductCategoryResponseJson>> { emitter ->
                emitter.onSuccess(
                    response,
                )
            },
        )
        // Then
        repository.getCategories("", "")
            .test()
            .assertNoErrors()
            .assertComplete()
    }

    @Test
    fun should_nullify_lastHash_when_is_forceLoad() {
        // Given
        val response = Response.success<ProductCategoryResponseJson>(
            ProductCategoryResponseJson(listOf()),
            Headers.Builder().add("etag", "").build(),
        )
        given(
            api.categories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(
            Single.create<Response<ProductCategoryResponseJson>> { emitter ->
                emitter.onSuccess(
                    response,
                )
            },
        )
        // When
        val test = repository.getCategories("abcd", "", forceLoad = true).test()

        // Then
        test.assertNoErrors()
            .assertComplete()

        then(api).should(once()).categories(isNull(), any(), any())
    }

    @Test
    fun should_error_when_get_categories_fails() {
        // Given
        given(
            api.categories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(
            Single.create<Response<ProductCategoryResponseJson>> { emitter ->
                emitter.onError(
                    Exception(),
                )
            },
        )
        // Then
        repository.getCategories("", "")
            .test()
            .assertError { true }
    }

    @Test
    fun should_not_modified_error_when_categories_fails_for_304() {
        // Given
        val response = Response.error<ProductCategoryResponseJson>(
            mock(),
            okhttp3.Response.Builder()
                .code(304)
                .message("")
                .protocol(Protocol.HTTP_1_0)
                .request(
                    Request.Builder()
                        .url("http://ere/e")
                        .build(),
                )
                .build(),
        )
        given(
            api.categories(
                any(),
                any(),
                any(),
            ),
        ).willReturn(
            Single.create<Response<ProductCategoryResponseJson>> { emitter ->
                emitter.onSuccess(
                    response,
                )
            },
        )
        // Then
        repository.getCategories("", "")
            .test()
            .assertError { it is NotModifiedException }
    }
}
