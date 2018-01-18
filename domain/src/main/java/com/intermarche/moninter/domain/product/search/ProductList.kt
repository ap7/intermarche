package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product

data class ProductList(val totalCount: Int,
                       val lastPageIndex: Int,
                       val totalPageCount: Int,
                       val products: List<Product>,
                       val filters: List<Query.Filter>) : Iterable<Product> by products {
    val size = products.size

    companion object {
        val EMPTY_PRODUCT_LIST = ProductList(
                totalCount = 0,
                lastPageIndex = 0,
                totalPageCount = 0,
                products = emptyList(),
                filters = emptyList()
        )
    }
}