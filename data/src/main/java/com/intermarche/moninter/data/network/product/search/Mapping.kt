package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.favourite.ListItemDetailsFilterJson
import com.intermarche.moninter.data.network.favourite.ListItemDetailsRequestJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CRITERIA
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO

internal fun Query.toJson() = ProductSearchRequestJson(keyword = text,
                                                       filters = filters.map { it.toJson() },
                                                       sortCriteria = sortCriteria.toJson(),
                                                       sortOrder = sortOrder.toJson(),
                                                       page = pageIndex,
                                                       pageSize = pageSize,
                                                       category = categoryId)

internal fun Query.toListItemDetailsRequestJson() = ListItemDetailsRequestJson(filters = filters.map { it.toListItemDetailsFilterJson() },
                                                                               page = pageIndex,
                                                                               pageSize = pageSize,
                                                                               sortCriteria = sortCriteria.toJson(),
                                                                               sortOrder = sortOrder.toJson())

internal fun Query.Filter.toListItemDetailsFilterJson() = ListItemDetailsFilterJson(id, type.toJson(), name, productCount)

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

internal fun Query.Filter.Type.toJson(): Int = when (this) {
    BRAND -> 1
    CRITERIA -> 2
    PROMO -> 3
    CATEGORY -> 4
}

internal fun Int.toFilterType(): Query.Filter.Type = when (this) {
    1 -> BRAND
    2 -> CRITERIA
    3 -> PROMO
    4 -> CATEGORY
    else -> throw IllegalArgumentException("Unknown value $this")
}

internal fun Query.Filter.toJson() = ProductSearchFilterJson(id, type.toJson(), name, productCount)

internal fun ProductsSearchResponseJson.toProductList() = ProductList(metadata.totalProductCount,
                                                                      metadata.currentPage,
                                                                      metadata.totalPages,
                                                                      products.map { it.toProduct() },
                                                                      filters.map { it.toFilter() })

internal fun ProductSearchFilterJson.toFilter() = Query.Filter(id, type.toFilterType(), name, productCount)