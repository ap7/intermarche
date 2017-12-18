package com.intermarche.moninter.domain.product.search

import io.reactivex.Single

interface ProductSearchRepository {
    fun searchProduct(query: Query): Single<ProductList>
}

