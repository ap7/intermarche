package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CRITERIA
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO

fun Query.SortOrder.toJson(): String = when (this) {
    Query.SortOrder.ASCENDING -> "CROISSANT"
    Query.SortOrder.DESCENDING -> "DECROISSANT"
}

fun Query.SortCriteria.toJson(): String = when (this) {
    Query.SortCriteria.FAVOURITES -> "FAVORIS"
    Query.SortCriteria.RELEVANCE -> "PERTINENCE"
    Query.SortCriteria.PRICE -> "PRIX"
    Query.SortCriteria.PRICE_PER_KILO -> "PRIXKG"
    Query.SortCriteria.BRAND -> "MARQUE"
}

fun Query.Filter.Type.toJson(): Int = when (this) {
    BRAND -> 1
    CRITERIA -> 2
    PROMO -> 3
    CATEGORY -> 4
}

fun Int.toFilterType(): Query.Filter.Type = when (this) {
    1 -> BRAND
    2 -> CRITERIA
    3 -> PROMO
    4 -> CATEGORY
    else -> throw IllegalArgumentException("Unknown value $this")
}

fun Query.Filter.toJson() = ProductSearchFilterJson(id, type.toJson(), name, productCount)

fun ProductSearchFilterJson.toFilter() = Query.Filter(id, type.toFilterType(), name, productCount)