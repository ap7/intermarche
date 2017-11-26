package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.domain.product.category.ProductCategory

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val response1 by lazy { ProductCategoryResponseJson(listOf(category1, category2)) }
        val category1 by lazy { ProductCategoryJson(1, "name1", "imageUrl1", 0, listOf(category2)) }
        val category2 by lazy { ProductCategoryJson(2, "name2", "imageUrl2", 4, null) }
    }

    class Domain {
        val category1 by lazy { ProductCategory(1, "name1", "imageUrl1", 0, true) }
        val category2 by lazy { ProductCategory(2, "name2", "imageUrl2", 4, false) }
    }
}