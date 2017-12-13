package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

interface ProductSearchRepository {
    fun searchProduct(query: Query): Single<List<Product>>

}

