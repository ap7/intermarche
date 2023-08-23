package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.shop.BaseProductListRepository
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single

interface ProductSearchRepository : BaseProductListRepository {
    fun inValidateSearchProductCache()
    fun usualProducts(
        accountId: String,
        store: Optional<Store>,
        noCache: Boolean = false,
    ): Single<List<Product>>

    fun autocompleteV3(storeId: String, keyword: String): Single<SearchSuggestions>
    fun invalidateCacheUsualProducts(accountId: String, store: Optional<Store>): Observable<Unit>
    fun deleteUsualProducts(accountId: String, products: List<String>): Completable
    fun getProductsByIdsNtf(storeId: String, productsIds: IntArray): Single<List<Product>>
    fun getProductsByEans(storeId: String, eanList: List<String>): Single<List<Product>>

    suspend fun getProductsByIds(storeId: String, ids: List<String>): Result<List<Product>>
}
