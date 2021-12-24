package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.domain.product.category.ProductCategory

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val response1 by lazy { ProductCategoryResponseJson(listOf(category1, category2)) }
        val category1 by lazy { ProductCategoryJson(1, "name1", "imageUrl1", 0, listOf(category2)) }
        val category2 by lazy { ProductCategoryJson(2, "name2", "imageUrl2", 4, null) }
        val category3 by lazy { ProductCategoryJson(3, "name2", "imageUrl2", null, listOf()) }
        val category4 by lazy { ProductCategoryJson(4, "name2", "imageUrl2", 3, listOf()) }
    }

    class Domain {
        val category1 by lazy { ProductCategory(1, "name1", "imageUrl1", 0, true) }
        val category2 by lazy { ProductCategory(2, "name2", "imageUrl2", 4, false) }
        val category3 by lazy { ProductCategory(3, "name2", "imageUrl2", 0, false) }
        val category4 by lazy { ProductCategory(4, "name2", "imageUrl2", 3, false) }
    }
}
