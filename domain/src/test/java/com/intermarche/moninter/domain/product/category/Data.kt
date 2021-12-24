package com.intermarche.moninter.domain.product.category

class Data {

    val categoryWithSubCategories by lazy { ProductCategory(0, "name", "imageUrl", 1, true) }
    val categoryWithoutCategories by lazy { ProductCategory(10, "name1", "imageUrl1", 11, false) }
}
