package com.intermarche.moninter.domain.product

import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>

    data class Query(val pos: String, val text: String, val page: Int, val sortOrder: SortOrder)
}
