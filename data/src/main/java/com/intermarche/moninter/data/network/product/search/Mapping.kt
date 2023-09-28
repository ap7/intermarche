package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.local.product.category.toDomain
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query

internal fun Query.toJson(isList: Boolean = false) = ProductSearchRequestJson(
    keyword = if (isList) null else text,
    filters = filters.map { it.toJson() },
    sortCriteria = sortCriteria.toJson(),
    sortOrder = sortOrder.toJson(),
    page = pageIndex,
    pageSize = pageSize,
    category = if (isList) null else categoryId,
    catalog = mapCatalog(isList, catalogType),
)

private fun mapCatalog(isList: Boolean = false, catalogTypes: List<CatalogType>): List<String>? {
    return if (isList) {
        null
    } else {
        catalogTypes.map { it.name }
    }
}

internal fun Query.SortOrder.toJson(): String = when (this) {
    Query.SortOrder.ASCENDING -> "CROISSANT"
    Query.SortOrder.DESCENDING -> "DECROISSANT"
}

internal fun Query.SortCriteria.toJson(): String = when (this) {
    Query.SortCriteria.FAVOURITES -> "FAVORIS"
    Query.SortCriteria.RELEVANCE -> "PERTINENCE"
    Query.SortCriteria.PRICE -> "PRIX"
    Query.SortCriteria.PRICE_PER_KILO -> "PRIXKG"
    Query.SortCriteria.BRAND -> "MARQUE"
}

internal fun FilterType.toJson(): Int = when (this) {
    FilterType.BRAND -> 1
    FilterType.CRITERIA -> 2
    FilterType.PROMO -> 3
    FilterType.CATEGORY -> 4
    FilterType.UNIVERSE -> 5
    is FilterType.CustomType -> this.parentType
}

internal fun Int.toFilterType(): FilterType? = when (this) {
    1 -> FilterType.BRAND
    2 -> FilterType.CRITERIA
    3 -> FilterType.PROMO
    4 -> FilterType.CATEGORY
    5 -> FilterType.UNIVERSE
    else -> null
}

internal fun Query.Filter.toJson() = ProductSearchFilterJson(
    id = id.toIntOrNull() ?: 0,
    type = type.toJson(),
    name = name,
    productCount = productCount ?: 0,
)

internal fun ProductsSearchResponseJson.toProductList(
    scoreLevelList: List<ScoreLevel> = emptyList(),
) =
    ProductList(
        totalCount = metadata.totalProductCount,
        lastPageIndex = metadata.currentPage,
        totalPageCount = metadata.totalPages,
        products = products.toProducts(scoreLevels = scoreLevelList),
        filters = filters.mapNotNull { it.toFilter() },
        itemsByPage = metadata.resultsPerPage,
        containsAlcohol = isPresentAlcoholProduct,
        redirectionShopId = redirectionShopId,
        luckyCartSearchCategoryId = metadata.categories?.filter {
            it.categoryId != null && it.productCount != null
        }?.maxByOrNull { it.productCount!! }?.categoryId,
        contributionTiles = contributionTiles.toDomain(),
        endCapProducts = endCapProducts.toDomain(),
    )

fun ProductSearchFilterJson.resolveFilterType(parentLabel: String): FilterType? {
    val categoryName: String = category?.categoryName ?: parentLabel
    val categoryId: Int? = category?.categoryId
    return if (categoryId != null) {
        FilterType.CustomType(name = categoryName, parentType = type, id = categoryId)
    } else {
        return type.toFilterType()
    }
}

fun ProductSearchFilterJson.toFilter(): Query.Filter? {
    val type = resolveFilterType(this.name)
    return type?.let {
        Query.Filter(
            id = id.toString(),
            type = it,
            name = name,
            productCount = productCount,
        )
    }
}

fun List<String>.itmIdsToRetrieveByIdsRequestJson(): RetrieveByIdsRequestJson =
    RetrieveByIdsRequestJson(
        items = map {
            RetrieveByIdsRequestJson.ProductItemJson(
                id = it,
                parentId = null,
                catalog = CatalogType.PDV.name,
            )
        },
    )

internal fun Iterable<EndCapProductJson>?.toDomain(): List<Product> =
    this?.map { it.toDomain() } ?: emptyList()

internal fun EndCapProductJson.toDomain(): Product {
    val title = this.title.orEmpty()
    return this.blockProduct.toProduct(
        endCapTitle = title,
    )
}
