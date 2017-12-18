package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product

class ProductList(val totalCount: Int,
                  val pageIndex: Int,
                  val totalPageCount: Int,
                  val products: List<Product>,
                  val filters: Collection<FilterGroup>) : Iterable<Product> by products {
    val size = products.size
}