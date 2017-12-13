package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.domain.product.search.Query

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