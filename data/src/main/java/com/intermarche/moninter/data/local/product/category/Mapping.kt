package com.intermarche.moninter.data.local.product.category

import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.domain.product.category.ProductCategory

internal fun ProductCategoryEntity.toCategory() = ProductCategory(
        categoryId,
        name,
        imageUrl,
        productCount,
        hasChildren
)

internal fun ProductCategoryJson.toEntity(order: Int, parentId: Int? = null) = ProductCategoryEntity(
        categoryId!!,
        name!!,
        imageUrl,
        productCount ?: 0,
        categories?.isNotEmpty() ?: false,
        parentId,
        order
)

internal fun Iterable<ProductCategoryJson>.toEntities(parentId: Int? = null,
                                                      destination: MutableList<ProductCategoryEntity> = mutableListOf())
        : List<ProductCategoryEntity> = destination.also { destination ->
    var order = 0
    forEach {
        destination.add(it.toEntity(order++, parentId))
        it.categories?.toEntities(it.categoryId, destination)
    }
}
