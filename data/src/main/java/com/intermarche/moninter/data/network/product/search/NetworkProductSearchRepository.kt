package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single
import timber.log.Timber
import java.lang.StringBuilder


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi, private val cache: Cache<ProductsSearchResponseJson>) : ProductSearchRepository {
    override fun searchProduct(storeId: String, query: Query): Single<ProductList> {
        val keyBuilder: StringBuilder = StringBuilder("")
        query.text?.let {
            keyBuilder.append(it)
        } ?: run {
            keyBuilder.append(query.categoryId ?: 0)
        }
        keyBuilder.append(storeId)
        keyBuilder.append(query.pageIndex)
        val key = keyBuilder.toString()
        return if (cache.get(key) != null) {
            Single.just(cache.get(key)).map {
                it.toProductList()
            }
        } else {
            productSearchApi.search(storeId, query.toJson()).map {
                cache.put(key, it)
                return@map it.toProductList()
            }

        }
    }

    override fun usualProducts(accountId: String): Single<List<Product>> {
        return productSearchApi.usualProducts(accountId)
                .map { it.map { it.toProduct() } }
    }

    override fun autocomplete(storeId: String, keyword: String): Single<List<String>> {
        return productSearchApi.autocomplete(storeId, keyword).map { it.suggestions }
    }
}
