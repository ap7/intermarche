package com.intermarche.moninter.data.local.product.category

import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.data.network.product.category.getImageGridUrl
import com.intermarche.moninter.data.network.product.category.getImageHomeUrl
import com.intermarche.moninter.domain.product.category.ProductCategory

fun ProductCategoryEntity.toCategory() = ProductCategory(
        categoryId,
        name,
        imageUrl,
        productCount,
        hasChildren,
        imageHomeUrl,
        isPresentAlcoholProduct,
        imageGridUrl
)

internal fun ProductCategoryJson.toEntity(order: Int, parentId: Int? = null) = ProductCategoryEntity(
        categoryId = categoryId!!,
        name = name!!,
        imageUrl = imageUrl,
        imageHomeUrl = getImageHomeUrl(),
        productCount = productCount ?: 0,
        hasChildren = categories?.isNotEmpty() ?: false,
        parentCategoryId = parentId,
        order = order,
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
        imageGridUrl = getImageGridUrl()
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
