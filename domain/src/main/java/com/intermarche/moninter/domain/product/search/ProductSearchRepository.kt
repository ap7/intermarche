package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

interface ProductSearchRepository {
    fun searchProduct(storeId: String, query: Query): Single<ProductList>
    fun usualProducts(accountId: String, storeId: String): Single<List<Product>>
}

