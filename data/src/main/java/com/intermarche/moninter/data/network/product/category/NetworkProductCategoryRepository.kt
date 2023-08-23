package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.NotModifiedException
import io.reactivex.Single
import java.net.HttpURLConnection.HTTP_NOT_MODIFIED

class NetworkProductCategoryRepository(
    private val productCategoryApi: ProductCategoryApi,
    private val cache: Cache<RawProductCategories>,
) {

    fun getCategories(
        lastHash: String?,
        storeId: String,
        forceLoad: Boolean = false,
    ): Single<RawProductCategories> {
        if (!forceLoad) {
            cache.get(storeId)?.let {
                return Single.just(it)
            }
        }
        val lastHash = if (forceLoad) null else lastHash
        return productCategoryApi
            .categories(lastHash, storeId)
            .map { response ->
                when {
                    response.isSuccessful -> RawProductCategories(
                        response.headers()["etag"]!!,
                        response.body()!!.categories,
                    )
                    response.code() == HTTP_NOT_MODIFIED -> throw NotModifiedException()
                    else -> throw Exception()
                }
            }.doOnSuccess { cache.put(storeId, it) }
    }
}

data class RawProductCategories(val hash: String, val categories: List<ProductCategoryJson>)
