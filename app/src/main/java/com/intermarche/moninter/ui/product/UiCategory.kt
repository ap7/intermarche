package com.intermarche.moninter.ui.product

import com.intermarche.moninter.domain.product.category.ProductCategory

data class UiCategory(
    val category: ProductCategory,
    val preselectedFiltersIds: List<String> = emptyList(),
) {
    val name: String = category.name
    val imageUrl: String? = category.imageUrl
}
