package com.intermarche.moninter.data.local.product.category

import com.intermarche.moninter.data.network.product.category.ContributionTileJson
import com.intermarche.moninter.data.network.product.category.ProductCategoryJson
import com.intermarche.moninter.data.network.product.category.getImageSquareUrl
import com.intermarche.moninter.data.network.product.category.toDomain
import com.intermarche.moninter.domain.product.category.ContributionTile
import com.intermarche.moninter.domain.product.category.ProductCategory

fun ProductCategoryEntity.toCategory() = ProductCategory(
    id = categoryId,
    name = name,
    imageUrl = imageUrl,
    productCount = productCount,
    hasSubCategories = hasChildren,
    isPresentAlcoholProduct = isPresentAlcoholProduct,
    imageSquareUrl = imageSquareUrl,
    shopId = shopId,
    contributionTiles = contributionTiles.toDomain(),
)

fun Iterable<ContributionTileJson>?.toDomain(): List<ContributionTile> =
    this?.mapNotNull { it.toDomain() } ?: emptyList()

internal fun ProductCategoryJson.toEntity(order: Int, parentId: Int? = null) =
    ProductCategoryEntity(
        categoryId = categoryId!!,
        name = name!!,
        imageUrl = imageUrl,
        productCount = productCount ?: 0,
        hasChildren = categories?.isNotEmpty() ?: false,
        parentCategoryId = parentId,
        order = order,
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
        imageSquareUrl = getImageSquareUrl(),
        shopId = shopId,
        contributionTiles = contributionTiles,
    )

internal fun Iterable<ProductCategoryJson>.toEntities(
    parentId: Int? = null,
    destination: MutableList<ProductCategoryEntity> = mutableListOf(),
): List<ProductCategoryEntity> =
    destination.also { destinationList ->
        var order = 0
        forEach {
            destinationList.add(it.toEntity(order++, parentId))
            it.categories?.toEntities(it.categoryId, destinationList)
        }
    }
