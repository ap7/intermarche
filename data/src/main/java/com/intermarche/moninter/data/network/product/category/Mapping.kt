package com.intermarche.moninter.data.network.product.category

import com.intermarche.moninter.data.network.product.category.ProductCategoryImageFormat.GRID
import com.intermarche.moninter.data.network.product.category.ProductCategoryImageFormat.PORTRAIT
import com.intermarche.moninter.domain.product.category.ProductCategory

internal fun ProductCategoryJson.toCategory() = ProductCategory(categoryId!!,
                                                                name!!,
                                                                imageUrl,
                                                                productCount ?: 0,
                                                                categories?.isNotEmpty() ?: false,
                                                                getImageHomeUrl(),
                                                                isPresentAlcoholProduct)


fun ProductCategoryJson.getImageHomeUrl() = images?.firstOrNull { it.format == PORTRAIT }?.url

fun ProductCategoryJson.getImageGridUrl() = images?.firstOrNull { it.format == GRID }?.url
