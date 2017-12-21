package com.intermarche.moninter.domain.product.search

import com.intermarche.moninter.domain.product.Product

class ProductList(val totalCount: Int,
                  val pageIndex: Int,
                  val totalPageCount: Int,
                  val products: List<Product>,
                  val filters: List<Query.Filter>) : Iterable<Product> by products {
    val size = products.size
}