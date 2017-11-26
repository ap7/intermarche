package com.intermarche.moninter.domain.product.category

data class ProductCategory(val id: Int,
                           val name: String,
                           val imageUrl: String?,
                           val productCount: Int,
                           val hasSubCategories: Boolean)
