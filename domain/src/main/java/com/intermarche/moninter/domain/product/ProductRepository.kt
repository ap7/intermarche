package com.intermarche.moninter.domain.product

import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>

    data class Query(val pos: String, val text: String, val page: Int, val sortOrder: SortOrder)
    enum class SortOrder(val value: Int) {
        DEFAULT(0),
        PRICE_ASC(1),
        PRICE_DESC(2),
        CAP_ASC(3),
        CAP_DESC(4)
    }
}
