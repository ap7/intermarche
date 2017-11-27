package com.intermarche.moninter.ui.product

import com.intermarche.moninter.domain.product.category.ProductCategory

data class UiCategory(val category: ProductCategory,
                      val imageUrl: String? = category.imageUrl) {
    val name: String = category.name
}