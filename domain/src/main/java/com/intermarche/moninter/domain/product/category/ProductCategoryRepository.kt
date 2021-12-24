package com.intermarche.moninter.domain.product.category

import io.reactivex.Completable
import io.reactivex.Observable

interface ProductCategoryRepository {
    fun observeUniverses(): Observable<List<ProductCategory>>
    fun observeCategories(parent: ProductCategory): Observable<List<ProductCategory>>
    fun observeCategories(): Observable<List<ProductCategory>>
    fun refresh(storeId: String, forceLoad: Boolean = false): Completable
}
