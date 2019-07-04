package com.intermarche.moninter.data.network.product.search

import android.annotation.SuppressLint
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber
import java.lang.StringBuilder


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi, private val cacheSearch: Cache<ProductsSearchResponseJson>, private val cacheUsualProducts: Cache<Array<ProductJson>>) : ProductSearchRepository {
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
        return if (cacheSearch.get(key) != null) {
            Single.just(cacheSearch.get(key)).map {
                it.toProductList()
            }
        } else {
            productSearchApi.search(storeId, query.toJson()).map {
                cacheSearch.put(key, it)
                return@map it.toProductList()
            }

        }
    }

    fun buildKeyForUsualProducts(accountId: String, store: Optional<Store>): String {
        val keyBuilder = StringBuilder("")
        keyBuilder.append("$accountId.")
        if (store.isPresent) {
            keyBuilder.append(store.value?.id)
        }
        return keyBuilder.toString()
    }

    @SuppressLint("CheckResult")
    override fun invalidateCacheUsualProducts(accountId: String, store: Optional<Store>): Observable<Unit> {
        return Observable.fromCallable {
            cacheUsualProducts.drop(key = buildKeyForUsualProducts(accountId, store = store))
        }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())

    }

    fun getUsualProductsFromNetwork(accountId: String, store: Optional<Store>): Single<List<Product>> {
        return productSearchApi.usualProducts(accountId)
                .map { list ->
                    val arrayCache = Array<ProductJson>(list.size) { index ->
                        list[index]
                    }
                    cacheUsualProducts.put(buildKeyForUsualProducts(accountId, store), arrayCache)
                    val resultList = list.map { it.toProduct() }
                    return@map resultList
                }
    }

    override fun usualProducts(accountId: String, store: Optional<Store>, noCache: Boolean): Single<List<Product>> {
        return if (noCache) {
            getUsualProductsFromNetwork(accountId, store)
        } else {
            cacheUsualProducts.get(buildKeyForUsualProducts(accountId, store))?.let {
                Single.just(it.toList()
                                    .map {
                                        it.toProduct()
                                    })
            } ?: kotlin.run {
                getUsualProductsFromNetwork(accountId, store)
            }
        }
    }

    override fun autocomplete(storeId: String, keyword: String): Single<List<String>> {
        return productSearchApi.autocomplete(storeId, keyword).map { it.suggestions }
    }
}
