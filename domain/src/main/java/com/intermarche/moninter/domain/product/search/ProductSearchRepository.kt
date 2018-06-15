package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

interface ProductSearchRepository {
    fun searchProduct(storeId: String, query: Query): Single<ProductList>
    fun usualProducts(accountId: String): Single<List<Product>>
    fun autocomplete(storeId: String, keyword: String): Single<List<String>>
}

