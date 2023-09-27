package com.intermarche.moninter.data.network.product.search

import androidx.annotation.WorkerThread
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.scan.ProductsEansRequestJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.data.product.endcap.EndCapApi
import com.intermarche.moninter.data.product.endcap.EndCapRequestJson
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.search.Family
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.SearchSuggestions
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkProductSearchRepository(
    private val productSearchApi: ProductSearchApi,
    private val cacheSearch: Cache<ProductsSearchResponseJson>,
    private val cacheUsualProducts: Cache<Array<ProductJson>>,
    private val scoreLevelsRepository: ScoreLevelsRepository,
    private val endCapApi: EndCapApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val trackingContextCollector: PartnerTrackingContextCollector,
) : ProductSearchRepository {
    companion object {
        private const val END_CAP_FILTER_PROD_COUNT: Int = 2
    }

    override fun getProductsByIdsNtf(
        storeId: String,
        productsIds: IntArray,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                return@flatMap productSearchApi.getProductDetailsByIdNtf(
                    storeId = storeId,
                    listIds = productsIds,
                )
                    .flatMapObservable {
                        Observable.fromIterable(it.products)
                    }.map {
                        it.toProduct(scoreLevels)
                    }.toList()
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getProductByQuery(
        storeId: String,
        query: Query,
        withCache: Boolean,
    ): Single<ProductList> {
        val queryJson = query.toJson()
        val key = generateQueryCacheKey(query, storeId, queryJson)
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                if (cacheSearch.get(key) != null && withCache) {
                    Single.just(cacheSearch.get(key)).map {
                        it.toProductList(scoreLevels)
                    }
                } else {
                    val isFirstPage = query.pageIndex == 1
                    if (isFirstPage) {
                        val originType = if (query.text.isNullOrBlank()) {
                            OriginType.ListProduct
                        } else {
                            OriginType.Search
                        }
                        trackingContextCollector.generateTrackingData(originType = originType)
                    }
                    productSearchApi.search(storeId, queryJson).map {
                        // IF FF TG V4 enabled we consume returned endCapProduct otherwise ignore.
                        if (FeatureFlippingConfig.isTgV4SearchEnabled()) {
                            it
                        } else {
                            // delete server returned endCap value when TGV4 disabled.
                            it.copy(endCapProducts = emptyList())
                        }
                    }.flatMap { response ->
                        Single.fromCallable {
                            Optional(createEndCapRequestIfNeeded(query, response))
                        }.flatMap { optionalEndCapRequest ->
                            if (optionalEndCapRequest.isPresent) {
                                endCapApi.fetchEndCapProducts(
                                    storeId = storeId,
                                    body = optionalEndCapRequest.get(),
                                ).onErrorReturnItem(emptyList())
                                    .map { endCapProducts ->
                                        response.copy(endCapProducts = endCapProducts)
                                    }
                            } else {
                                Single.just(response)
                            }
                        }
                    }.map {
                        if (withCache) {
                            cacheSearch.put(key, it)
                        }
                        return@map it.toProductList(scoreLevels)
                    }
                }
            }
    }

    private fun generateQueryCacheKey(
        query: Query,
        storeId: String,
        queryJson: ProductSearchRequestJson,
    ): String {
        val keyBuilder = StringBuilder("")
        query.text?.let {
            keyBuilder.append(it)
        } ?: run {
            keyBuilder.append(query.categoryId ?: 0)
        }
        keyBuilder.append(storeId)
        keyBuilder.append(query.pageIndex)
        keyBuilder.append(queryJson.catalog.toString())
        return keyBuilder.toString()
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

    override fun invalidateCacheUsualProducts(
        accountId: String,
        store: Optional<Store>,
    ): Observable<Unit> {
        return Observable.fromCallable {
            cacheUsualProducts.drop(key = buildKeyForUsualProducts(accountId, store = store))
        }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    private fun getUsualProductsFromNetwork(
        accountId: String,
        store: Optional<Store>,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .flatMap { scoreLevels ->
                productSearchApi.usualProducts(accountId)
                    .map { list ->
                        val arrayCache = Array<ProductJson>(list.size) { index ->
                            list[index]
                        }
                        cacheUsualProducts.put(
                            buildKeyForUsualProducts(accountId, store),
                            arrayCache,
                        )
                        val resultList = list.toProducts(scoreLevels = scoreLevels)
                        return@map resultList
                    }
            }
    }

    override fun usualProducts(
        accountId: String,
        store: Optional<Store>,
        noCache: Boolean,
    ): Single<List<Product>> {
        return if (noCache) {
            getUsualProductsFromNetwork(accountId, store)
        } else {
            cacheUsualProducts.get(buildKeyForUsualProducts(accountId, store))?.let {
                scoreLevelsRepository.getScoreLevels()
                    .flatMap { scoreLevels ->
                        Single.just(it.toList().toProducts(scoreLevels = scoreLevels))
                    }
            } ?: kotlin.run {
                getUsualProductsFromNetwork(accountId, store)
            }
        }
    }

    override fun deleteUsualProducts(accountId: String, products: List<String>): Completable {
        return productSearchApi.deleteUsualProducts(accountId, products)
    }

    override fun autocompleteV3(storeId: String, keyword: String): Single<SearchSuggestions> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                productSearchApi.autocompleteV3(storeId, keyword).map { response ->
                    SearchSuggestions(
                        response.families?.map {
                            Family(it.id, it.name)
                        },
                        response.products?.map {
                            it.toProduct(scoreLevels)
                        },
                        response.propositions,
                    )
                }
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getProductsByEans(
        storeId: String,
        eanList: List<String>,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                productSearchApi.getProductsByEans(storeId, ProductsEansRequestJson(eanList))
                    .map {
                        it.products.map {
                            it.toProduct(scoreLevels)
                        }
                    }
            }
    }

    override suspend fun getProductsByIds(
        storeId: String,
        ids: List<String>,
    ): Result<List<Product>> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            productSearchApi.getProductsByIds(
                storeId = storeId,
                body = ids.itmIdsToRetrieveByIdsRequestJson(),
            )
        }.mapCatching {
            it.products.map { it.toProduct() }
        }
    }

    @WorkerThread
    private fun Query.verifyFetchEndCapRules(): Boolean {
        return pageIndex == 1 && categoryId != null && shopCategory == null && filters.isEmpty()
    }

    @WorkerThread
    private fun createEndCapRequestIfNeeded(
        query: Query,
        responseJson: ProductsSearchResponseJson,
    ): EndCapRequestJson? {
        // we can execute endCap call when TGV4 is disabled or fallback enabled and empty TG response.
        // We need this check because TGV4 is progressive deployed by Store.
        val isFallbackEndCapEnabled = FeatureFlippingConfig.isTgV4FallbackEndcapEnabled() &&
            responseJson.endCapProducts.isNullOrEmpty()
        val canExecuteEndCapFallback =
            !FeatureFlippingConfig.isTgV4SearchEnabled() || isFallbackEndCapEnabled
        val categoryId = query.categoryId
        return if (canExecuteEndCapFallback && categoryId != null &&
            query.verifyFetchEndCapRules()
        ) {
            responseJson.products.take(END_CAP_FILTER_PROD_COUNT).mapNotNull { it.ean13 }
                .takeUnless { it.isEmpty() }
                ?.let { eanList ->
                    EndCapRequestJson(familyId = categoryId, eans = eanList)
                }
        } else {
            null
        }
    }
}
