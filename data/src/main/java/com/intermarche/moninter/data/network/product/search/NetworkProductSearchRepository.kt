package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.feature_flipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi, private val cacheSearch: Cache<ProductsSearchResponseJson>, private val cacheUsualProducts: Cache<Array<ProductJson>>, private val scoreLevelsRepository: ScoreLevelsRepository) : ProductSearchRepository {
    override fun getProductsByIdsNtf(storeId: String, productsIds: IntArray): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
                .onErrorReturn { emptyList() }
                .flatMap {scoreLevels->
                return@flatMap    productSearchApi.getProductDetailsByIdNtf(storeId = storeId, listIds = productsIds)
                            .flatMapObservable {
                                Observable.fromIterable(it.products)
                            }.map {
                                it.toProduct(scoreLevels)
                            }.toList()
                }
                .subscribeOn(Schedulers.io())



    }


    override fun searchProduct(storeId: String, query: Query, withCache: Boolean): Single<ProductList> {
        val keyBuilder = StringBuilder("")
        query.text?.let {
            keyBuilder.append(it)
        } ?: run {
            keyBuilder.append(query.categoryId ?: 0)
        }
        keyBuilder.append(storeId)
        keyBuilder.append(query.pageIndex)
        val key = keyBuilder.toString()
        return scoreLevelsRepository.getScoreLevels()
                .onErrorReturn { emptyList() }
                .flatMap { scoreLevels ->
                    if (cacheSearch.get(key) != null && withCache) {
                        Single.just(cacheSearch.get(key)).map {
                            it.toProductList(scoreLevels)
                        }
                    } else {
                        scoreLevelsRepository
                        productSearchApi.search(storeId, query.toJson()).map {
                            if (withCache) {
                                cacheSearch.put(key, it)
                            }
                            return@map it.toProductList(scoreLevels)
                        }
                    }
                }
    }

    override fun inValidateSearchProductCache() {
        cacheSearch.clear()
     }

    private fun buildKeyForUsualProducts(accountId: String, store: Optional<Store>): String {
        val keyBuilder = StringBuilder("")
        keyBuilder.append("$accountId.")
        if (store.isPresent) {
            keyBuilder.append(store.value?.id)
        }
        return keyBuilder.toString()
    }

    override fun invalidateCacheUsualProducts(accountId: String, store: Optional<Store>): Observable<Unit> {
        return Observable.fromCallable {
            cacheUsualProducts.drop(key = buildKeyForUsualProducts(accountId, store = store))
        }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())

    }

    private fun getUsualProductsFromNetwork(accountId: String, store: Optional<Store>): Single<List<Product>> {
        return if (FeatureFlippingConfig.isScoreInnitEnabled()) {
            scoreLevelsRepository.getScoreLevels()
        } else {
            Single.just(emptyList())
        }
                .flatMap { scoreLevels ->
                    productSearchApi.usualProducts(accountId)
                            .map { list ->
                                val arrayCache = Array<ProductJson>(list.size) { index ->
                                    list[index]
                                }
                                cacheUsualProducts.put(buildKeyForUsualProducts(accountId, store), arrayCache)
                                val resultList = list.map { it.toProduct(scoreLevels) }
                                return@map resultList
                            }
                }

    }

    override fun usualProducts(accountId: String, store: Optional<Store>, noCache: Boolean): Single<List<Product>> {
        return if (noCache) {
            getUsualProductsFromNetwork(accountId, store)
        } else {
            cacheUsualProducts.get(buildKeyForUsualProducts(accountId, store))?.let {
                if (FeatureFlippingConfig.isScoreInnitEnabled()) {
                    scoreLevelsRepository.getScoreLevels()
                } else {
                    Single.just(emptyList())
                }.flatMap { scoreLevels ->
                    Single.just(it.toList()
                                        .map {
                                            it.toProduct(scoreLevels)
                                        })
                }

            } ?: kotlin.run {
                getUsualProductsFromNetwork(accountId, store)
            }
        }
    }


    override fun deleteUsualProducts(accountId: String, products: List<String>): Completable {
        return productSearchApi.deleteUsualProducts(accountId, products)
    }


    override fun autocomplete(storeId: String, keyword: String): Single<List<String>> {
        return productSearchApi.autocomplete(storeId, keyword).map { it.suggestions }
    }
}
