package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.domain.product.category.ProductCategory

data class UiCategory(val category: ProductCategory,
                      val imageUrl: String?) {
    val name: String = category.name
}