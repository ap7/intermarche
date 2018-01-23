package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.domain.product.category.ProductCategory

internal fun ProductCategoryJson.toCategory() = ProductCategory(categoryId!!,
                                                                name!!,
                                                                imageUrl,
                                                                productCount ?: 0,
                                                                categories?.isNotEmpty() ?: false)

